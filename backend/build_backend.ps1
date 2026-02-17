                                                                                        
$source = "D:\software\IntelliJ IDEA 2025.1.2\plugins\maven\lib\maven3"
$dest = ".\maven_temp"
Copy-Item -Path $source -Destination $dest -Recurse -Force
& ".\maven_temp\bin\mvn.cmd" clean package -DskipTests
Remove-Item -Path $dest -Recurse -Force
