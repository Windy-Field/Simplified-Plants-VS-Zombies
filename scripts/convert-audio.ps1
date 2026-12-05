param(
    [string] $SourceDirectory = '',
    [string] $OutputDirectory = ''
)

# 将游戏实际使用的原版背景音乐与音效转码为标准 16-bit PCM WAV
# 这样做可以让项目直接依赖 JDK 内置的 javax.sound.sampled，不引入任何第三方解码库

$ErrorActionPreference = 'Stop'

$root = Split-Path -Parent $PSScriptRoot
if ([string]::IsNullOrWhiteSpace($SourceDirectory)) {
    $SourceDirectory = Join-Path $root 'assets\audio'
}
if ([string]::IsNullOrWhiteSpace($OutputDirectory)) {
    $OutputDirectory = Join-Path $SourceDirectory 'wav'
}

if (-not (Test-Path -LiteralPath $SourceDirectory)) {
    throw "找不到音频源目录：$SourceDirectory"
}

$ffmpegCommand = Get-Command ffmpeg -ErrorAction SilentlyContinue
if ($null -eq $ffmpegCommand) {
    throw '找不到 ffmpeg 命令，请先确认系统已安装 ffmpeg 并加入 PATH'
}

if (-not (Test-Path -LiteralPath $OutputDirectory)) {
    New-Item -ItemType Directory -Path $OutputDirectory | Out-Null
}

# 映射表：键为输出的 WAV 文件名（不含扩展名），值为源 MP3 文件名
$musicFiles = @{
    'bgm_menu' = 'Faster.mp3'
    'bgm_choose' = 'Look up at the Sky.mp3'
    'bgm_almanac' = 'plantsgarden.mp3'
    'bgm_day' = 'UraniwaNi.mp3'
    'bgm_night' = 'Mountains.mp3'
    'bgm_pool_day' = 'Watery Graves.mp3'
    'bgm_pool_night' = 'Kitanai Sekai.mp3'
    'bgm_bowling' = 'Loonboon.mp3'
    'bgm_conveyor' = 'Ultimate Battle.mp3'
}

$effectNames = @(
    'readysetplant', 'winmusic', 'losemusic', 'scream', 'awooga', 'finalwave', 'evillaugh',
    'buttonclick', 'tap', 'gravebutton', 'seedlift', 'bleep', 'shovel', 'points', 'plant1', 'plant2',
    'kernelpult', 'kernelpult2', 'puff', 'firepea', 'ignite', 'splat1', 'splat2', 'splat3',
    'plastichit', 'shieldhit', 'shieldhit2', 'cherrybomb', 'jalapeno', 'frozen', 'dirt_rise',
    'potato_mine', 'squash_hmm', 'chomp', 'chompsoft', 'bowling', 'bowlingimpact', 'bowlingimpact2',
    'explosion', 'lawnmower', 'newspaper_rarrgh2', 'gargantuar_thump', 'jackinthebox',
    'groan1', 'groan2', 'groan3', 'groan4', 'groan5', 'groan6'
)

# 将单个源文件转码为 22050Hz 单声道 16-bit PCM WAV，优先读取 mp3，损坏时回退同名 ogg
# 参数 TrimTail 为真时同时裁去开头与结尾静音，为假时只裁去开头静音保留尾音衰减
function Convert-SingleAudio {
    param(
        [string] $SourceBaseName,
        [string] $TargetName,
        [switch] $TrimTail
    )

    $mp3Path = Join-Path $SourceDirectory ($SourceBaseName + '.mp3')
    $oggPath = Join-Path $SourceDirectory ($SourceBaseName + '.ogg')
    $targetPath = Join-Path $OutputDirectory ($TargetName + '.wav')

    $inputPath = $mp3Path
    if (-not (Test-Path -LiteralPath $inputPath)) {
        $inputPath = $oggPath
    }
    if (-not (Test-Path -LiteralPath $inputPath)) {
        throw "缺少原始音频文件：$SourceBaseName"
    }

    $filter = 'silenceremove=start_periods=1:start_duration=0:start_threshold=-45dB'
    if ($TrimTail) {
        $filter = $filter + ',areverse,silenceremove=start_periods=1:start_duration=0:start_threshold=-45dB,areverse'
    }

    & $ffmpegCommand.Source '-y' '-v' 'error' '-i' $inputPath '-af' $filter '-ar' '22050' '-ac' '1' '-sample_fmt' 's16' $targetPath
    if ($LASTEXITCODE -ne 0 -and $inputPath -ne $oggPath -and (Test-Path -LiteralPath $oggPath)) {
        Write-Warning "MP3 转码失败，尝试使用 OGG：$SourceBaseName"
        & $ffmpegCommand.Source '-y' '-v' 'error' '-i' $oggPath '-af' $filter '-ar' '22050' '-ac' '1' '-sample_fmt' 's16' $targetPath
    }
    if ($LASTEXITCODE -ne 0) {
        throw "音频转码失败：$SourceBaseName"
    }
}

foreach ($entry in $musicFiles.GetEnumerator()) {
    $baseName = [System.IO.Path]::GetFileNameWithoutExtension($entry.Value)
    Convert-SingleAudio -SourceBaseName $baseName -TargetName $entry.Key -TrimTail
}

foreach ($name in $effectNames) {
    Convert-SingleAudio -SourceBaseName $name -TargetName $name
}

$wavFiles = Get-ChildItem -LiteralPath $OutputDirectory -Filter '*.wav' -File
$totalBytes = ($wavFiles | Measure-Object -Property Length -Sum).Sum
$totalMegabytes = [math]::Round($totalBytes / 1MB, 2)
Write-Host ("转码完成：共生成 {0} 个 WAV 文件，总大小 {1} MB" -f $wavFiles.Count, $totalMegabytes)
