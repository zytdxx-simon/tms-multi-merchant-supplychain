@echo off
echo ====================================
echo WeChat Mini Program Build Guide
echo ====================================
echo.
echo STEP 1: Clean build cache
echo ====================================
cd /d "%~dp0"
if exist unpackage (
    rmdir /s /q unpackage
    echo [OK] Deleted unpackage
)
if exist node_modules\.cache (
    rmdir /s /q node_modules\.cache  
    echo [OK] Deleted cache
)
echo.
echo STEP 2: Production Build in HBuilderX
echo ====================================
echo.
echo IMPORTANT: You must use PRODUCTION mode, not development mode!
echo.
echo Method 1: HBuilderX (Recommended)
echo -----------------------------------
echo 1. Open project in HBuilderX
echo 2. Click menu: Run -> Run to Mini Program Simulator -> WeChat
echo 3. WAIT for compilation
echo 4. Click menu: Release -> Release to Mini Program
echo 5. Select PRODUCTION environment
echo 6. Fill in version number and description
echo 7. Click Upload
echo.
echo Method 2: WeChat DevTools Only
echo -----------------------------------
echo 1. In HBuilderX: Run -> Build -> WeChat Mini Program
echo 2. Select PRODUCTION mode
echo 3. After build, open unpackage/dist/build/mp-weixin in WeChat DevTools
echo 4. Click Upload
echo.
echo NOTE:
echo -----------------------------------
echo - Development mode (dev): NO optimization, large size
echo - Production mode (build): WITH optimization, small size
echo - Must use "build" folder, not "dev" folder!
echo.
pause
