$ErrorActionPreference = 'Stop'
$modules = "$HOME/.gradle/caches/modules-2/files-2.1"
function Get-CachedJar([string] $path, [string] $pattern) {
    $file = Get-ChildItem "$modules/$path" -Filter $pattern -Recurse | Sort-Object LastWriteTime -Descending | Select-Object -First 1
    if (!$file) { throw "Missing $pattern in the local Gradle cache" }
    return $file.FullName
}
$classpath = @(
    "app/build/tmp/kotlin-classes/debug"
    (Get-CachedJar "org.jetbrains.kotlin/kotlin-stdlib" "kotlin-stdlib-*.jar")
    (Get-CachedJar "com.google.code.gson/gson" "gson-*.jar")
) -join [IO.Path]::PathSeparator
java "-Dfile.encoding=UTF-8" --class-path $classpath tools/ExportWeb.java
if ($LASTEXITCODE) { throw "Web catalog export failed" }
