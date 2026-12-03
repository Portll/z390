@if /I "%1" == "tron" (echo on) else (echo off)
rem regression test z390 instructions
rem 2022-03-28 DSH TESTLITS added for issue #327
rem 2022-05-07 DSH TESTDC1-3, TESTASC1 for issue #233
setlocal
if /I "%1" == "tron" (set z_TraceMode=tron
                      shift /1
              ) else (if /I "%1" == "troff" (set z_TraceMode=troff
                                             shift /1
                                     ) else (set z_TraceMode=)
                      )
set /A z_NestLevel=%z_NestLevel%+1
rem ----- Lvl(%z_NestLevel%) Start %0 %1 %2 %3 %4 %5 %6 %7 %8 %9

pushd %~dps0..\..
call bat\asm   %z_TraceMode% tests\testins1  trace sysmac(mac) noloadhigh                     || goto error
call bat\asmlg %z_TraceMode% tests\testins2  trace sysmac(mac) noloadhigh                     || goto error
call bat\asmlg %z_TraceMode% tests\testins3  trace sysmac(mac) noloadhigh                     || goto error
call bat\asmlg %z_TraceMode% tests\testins4  trace sysmac(mac) noloadhigh                     || goto error
call bat\asmlg %z_TraceMode% tests\testins5  trace sysmac(mac) noloadhigh optable(z390)       || goto error
call bat\asmlg %z_TraceMode% tests\testdfp1  trace sysmac(mac) noloadhigh optable(z390)       || goto error
call bat\asmlg %z_TraceMode% tests\testdfp2  trace sysmac(mac) noloadhigh optable(z390)       || goto error
call bat\asmlg %z_TraceMode% tests\testlits  trace sysmac(mac) noloadhigh optable(z390)       || goto error
call bat\asmlg %z_TraceMode% tests\TEDIT     trace sysmac(mac) noloadhigh optable(z390)       || goto error
call bat\asmlg %z_TraceMode% rt\mlc\TESTAMPS trace sysmac(mac) noloadhigh optable(z390)       || goto error
call bat\asmlg %z_TraceMode% rt\mlc\IS215    trace sysmac(mac) noloadhigh                     || goto error
call bat\asmlg %z_TraceMode% rt\mlc\IS596    trace sysmac(mac) noloadhigh noinit              || goto error
call bat\asml  %z_TraceMode% rt\mlc\IS658LD  trace sysmac(mac) noloadhigh                     || goto error
call bat\asmlg %z_TraceMode% rt\mlc\IS658    trace sysmac(mac) noloadhigh                     || goto error
call bat\asmlg %z_TraceMode% rt\mlc\IS658    trace sysmac(mac)                                || goto error
call bat\asmlg %z_TraceMode% rt\mlc\IS659    trace sysmac(mac) noloadhigh                     || goto error
call bat\asmlg %z_TraceMode% rt\mlc\IS660    trace sysmac(mac) noloadhigh                     || goto error
call bat\asm   %z_TraceMode% rt\mlc\IS750    trace sysmac(mac) noloadhigh
     if %ERRORLEVEL% NEQ 12 goto error
call bat\asm   %z_TraceMode% rt\mlc\IS704    trace sysmac(mac) noloadhigh optable(z390) notiming
     if %ERRORLEVEL% NEQ 12 goto error
rem Compare AZ390 diagnostic lines only (filter out MZ390 framing + FID= path)
findstr /v /c:"MZ390" /c:"FID=" rt\mlc\IS704.ERR > rt\mlc\IS704.ERR.flt
fc rt\mlc\IS704.ERR.flt rt\mlc\IS704.TF1 > nul || goto error
del rt\mlc\IS704.ERR.flt
call bat\asm   %z_TraceMode% rt\mlc\IS943    trace sysmac(mac)                                || goto error
rem IS14 writes crafted load modules IS14A-C, IS14E-G (rejected) and IS14D (valid)
call bat\asmlg %z_TraceMode% rt\mlc\IS14     trace sysmac(mac) noloadhigh                     || goto error
call bat\exec  %z_TraceMode% rt\mlc\IS14A
     if %ERRORLEVEL% NEQ 16 goto error
findstr /c:"EZ390E error 127" rt\mlc\IS14A.LOG > nul || goto error
call bat\exec  %z_TraceMode% rt\mlc\IS14B
     if %ERRORLEVEL% NEQ 16 goto error
findstr /c:"EZ390E error 127" rt\mlc\IS14B.LOG > nul || goto error
call bat\exec  %z_TraceMode% rt\mlc\IS14C
     if %ERRORLEVEL% NEQ 16 goto error
findstr /c:"EZ390E error 128" rt\mlc\IS14C.LOG > nul || goto error
call bat\exec  %z_TraceMode% rt\mlc\IS14E
     if %ERRORLEVEL% NEQ 16 goto error
findstr /c:"EZ390E error 127" rt\mlc\IS14E.LOG > nul || goto error
call bat\exec  %z_TraceMode% rt\mlc\IS14F
     if %ERRORLEVEL% NEQ 16 goto error
findstr /c:"EZ390E error 128" rt\mlc\IS14F.LOG > nul || goto error
call bat\exec  %z_TraceMode% rt\mlc\IS14G
     if %ERRORLEVEL% NEQ 16 goto error
findstr /c:"EZ390E error  18" rt\mlc\IS14G.LOG > nul || goto error
rem IS27 writes bad load modules IS27A-D; loader errors must name the module, not IS27
call bat\asmlg %z_TraceMode% rt\mlc\IS27     trace sysmac(mac) noloadhigh                     || goto error
call bat\exec  %z_TraceMode% rt\mlc\IS27 PARM(A)
     if %ERRORLEVEL% NEQ 16 goto error
findstr /c:"EZ390E error 119 invalid RLD length in load module - IS27A " rt\mlc\IS27.LOG > nul || goto error
call bat\exec  %z_TraceMode% rt\mlc\IS27 PARM(B)
     if %ERRORLEVEL% NEQ 16 goto error
findstr /c:"EZ390E error 120 loader 2 byte RLD address 00000004 too high in - IS27B" rt\mlc\IS27.LOG > nul || goto error
call bat\exec  %z_TraceMode% rt\mlc\IS27 PARM(C)
     if %ERRORLEVEL% NEQ 16 goto error
findstr /c:"EZ390E error 121 loader 3 byte RLD address too high in - IS27C" rt\mlc\IS27.LOG > nul || goto error
call bat\exec  %z_TraceMode% rt\mlc\IS27 PARM(D)
     if %ERRORLEVEL% NEQ 16 goto error
findstr /c:"EZ390E error  15 getmain for svc 8 load failed - PGM=IS27D LEN=" rt\mlc\IS27.LOG > nul || goto error

call bat\asml  %z_TraceMode% rt\mlc\T714M1   trace sysmac(mac)                                || goto error
call bat\asml  %z_TraceMode% rt\mlc\T714M2   trace sysmac(mac) rmode31                        || goto error
call bat\asml  %z_TraceMode% rt\mlc\T714M3   trace sysmac(mac)                                || goto error
call bat\asml  %z_TraceMode% rt\mlc\T714A    trace sysmac(mac)                                || goto error
call bat\asml  %z_TraceMode% rt\mlc\T714B    trace sysmac(mac)                                || goto error
call bat\exec  %z_TraceMode% rt\mlc\T714A    trace noinit noloadhigh                          || goto error
call bat\exec  %z_TraceMode% rt\mlc\T714A    trace noinit                                     || goto error
call bat\exec  %z_TraceMode% rt\mlc\T714A    trace noinit noloadhigh mem(32)                  || goto error
call bat\exec  %z_TraceMode% rt\mlc\T714A    trace noinit mem(32)                             || goto error

call bat\asmlg %z_TraceMode% rt\mlc\GETMINI  trace sysmac(mac) noloadhigh optable(z390)       || goto error
call bat\asmlg %z_TraceMode% rt\mlc\TESTDC1  trace sysmac(mac) noloadhigh optable(z390)       || goto error
call bat\asmlg %z_TraceMode% rt\mlc\TESTASC1 trace sysmac(mac) noloadhigh optable(z390) ASCII || goto error
call bat\asmlg %z_TraceMode% rt\mlc\TESTDC2  trace sysmac(mac) noloadhigh optable(z390)       || goto error
call bat\asmlg %z_TraceMode% rt\mlc\TESTDC3  trace sysmac(mac) noloadhigh optable(z390)       || goto error
call bat\asml  %z_TraceMode% rt\mlc\TESTX2C  trace sysmac(mac) noloadhigh optable(z390)       || goto error
call bat\asmlg %z_TraceMode% rt\mlc\TB2CX2C  trace sysmac(mac) noloadhigh                     || goto error
call bat\asmlg %z_TraceMode% rt\mlc\TLPSW    trace sysmac(mac) noloadhigh                     || goto error
call bat\asm   %z_TraceMode% rt\mlc\ATTRIB$O trace sysmac(mac)                                || goto error
call rt\bat\ZOPCHECK %z_TraceMode%                                                            || goto error

rem -- all checks passed without issue
set z_ReturnCode=0
goto return

:error
if %ERRORLEVEL% EQU 0 (set z_ReturnCode=6
               ) else (set z_ReturnCode=%ERRORLEVEL%)
echo %0 ERROR: Encountered RC %z_ReturnCode% - exiting
:return
popd
rem ----- Lvl(%z_NestLevel%)  End %0 %1 %2 %3 %4 %5 %6 %7 %8 %9
exit /b %z_ReturnCode%
