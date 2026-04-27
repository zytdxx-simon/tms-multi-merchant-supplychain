@echo off
cd /d "%~dp0"
echo Cleaning unpackage directory...
if exist unpackage (
    rmdir /s /q unpackage
    echo Delete unpackage success!
) else (
    echo unpackage not found
)
echo.
echo Cleaning node_modules cache...
if exist node_modules\.cache (
    rmdir /s /q node_modules\.cache
    echo Delete cache success!
) else (
    echo cache not found
)
echo.
echo Clean completed! Please reopen WeChat DevTools and rebuild.
pause
