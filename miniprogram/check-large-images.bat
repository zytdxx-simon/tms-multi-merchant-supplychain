@echo off
echo ====================================
echo Find Large Images (> 100KB)
echo ====================================
cd /d "%~dp0static"
echo.
echo Large images found:
for /r %%f in (*.png *.jpg *.jpeg *.gif *.bmp) do (
    for %%s in ("%%f") do (
        if %%~zs gtr 102400 (
            set /a size=%%~zs/1024
            echo [!size!KB] %%~nxf - %%~dpf
        )
    )
)
echo.
echo Done!
pause
