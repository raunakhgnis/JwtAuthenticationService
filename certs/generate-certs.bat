@echo off
REM ============================================
REM mTLS Certificate Generation Script (Windows)
REM Creates CA, service certificates, keystores, and truststores
REM ============================================

echo ====================================
echo mTLS Certificate Generator
echo ====================================

set CERTS_DIR=%~dp0
set PASSWORD=changeit
set VALIDITY=365
set KEY_SIZE=2048

REM Create directories
if not exist "%CERTS_DIR%\ca" mkdir "%CERTS_DIR%\ca"
if not exist "%CERTS_DIR%\services" mkdir "%CERTS_DIR%\services"

echo.
echo [1/6] Generating Certificate Authority (CA)...
REM Generate CA private key and certificate
keytool -genkeypair -alias ca ^
    -keyalg RSA -keysize %KEY_SIZE% ^
    -validity %VALIDITY% ^
    -dname "CN=Auth System CA, OU=Security, O=Auth System, L=City, ST=State, C=US" ^
    -keystore "%CERTS_DIR%\ca\ca.p12" ^
    -storepass %PASSWORD% -keypass %PASSWORD% ^
    -storetype PKCS12 ^
    -ext bc:c

REM Export CA certificate
keytool -exportcert -alias ca ^
    -keystore "%CERTS_DIR%\ca\ca.p12" ^
    -storepass %PASSWORD% ^
    -file "%CERTS_DIR%\ca\ca.crt" ^
    -rfc

echo [2/6] Generating API Gateway certificate...
REM Generate Gateway certificate
keytool -genkeypair -alias gateway ^
    -keyalg RSA -keysize %KEY_SIZE% ^
    -validity %VALIDITY% ^
    -dname "CN=api-gateway, OU=Gateway, O=Auth System, L=City, ST=State, C=US" ^
    -keystore "%CERTS_DIR%\services\gateway.p12" ^
    -storepass %PASSWORD% -keypass %PASSWORD% ^
    -storetype PKCS12 ^
    -ext "SAN=dns:localhost,dns:api-gateway,ip:127.0.0.1"

REM Create CSR
keytool -certreq -alias gateway ^
    -keystore "%CERTS_DIR%\services\gateway.p12" ^
    -storepass %PASSWORD% ^
    -file "%CERTS_DIR%\services\gateway.csr"

REM Sign with CA
keytool -gencert -alias ca ^
    -keystore "%CERTS_DIR%\ca\ca.p12" ^
    -storepass %PASSWORD% ^
    -infile "%CERTS_DIR%\services\gateway.csr" ^
    -outfile "%CERTS_DIR%\services\gateway-signed.crt" ^
    -ext "SAN=dns:localhost,dns:api-gateway,ip:127.0.0.1" ^
    -validity %VALIDITY%

REM Import CA and signed cert
keytool -importcert -alias ca -trustcacerts ^
    -keystore "%CERTS_DIR%\services\gateway.p12" ^
    -storepass %PASSWORD% ^
    -file "%CERTS_DIR%\ca\ca.crt" -noprompt

keytool -importcert -alias gateway ^
    -keystore "%CERTS_DIR%\services\gateway.p12" ^
    -storepass %PASSWORD% ^
    -file "%CERTS_DIR%\services\gateway-signed.crt" -noprompt

echo [3/6] Generating Auth Service certificate...
REM Generate Auth Service certificate
keytool -genkeypair -alias auth-service ^
    -keyalg RSA -keysize %KEY_SIZE% ^
    -validity %VALIDITY% ^
    -dname "CN=auth-service, OU=Auth, O=Auth System, L=City, ST=State, C=US" ^
    -keystore "%CERTS_DIR%\services\auth-service.p12" ^
    -storepass %PASSWORD% -keypass %PASSWORD% ^
    -storetype PKCS12 ^
    -ext "SAN=dns:localhost,dns:auth-service,ip:127.0.0.1"

keytool -certreq -alias auth-service ^
    -keystore "%CERTS_DIR%\services\auth-service.p12" ^
    -storepass %PASSWORD% ^
    -file "%CERTS_DIR%\services\auth-service.csr"

keytool -gencert -alias ca ^
    -keystore "%CERTS_DIR%\ca\ca.p12" ^
    -storepass %PASSWORD% ^
    -infile "%CERTS_DIR%\services\auth-service.csr" ^
    -outfile "%CERTS_DIR%\services\auth-service-signed.crt" ^
    -ext "SAN=dns:localhost,dns:auth-service,ip:127.0.0.1" ^
    -validity %VALIDITY%

keytool -importcert -alias ca -trustcacerts ^
    -keystore "%CERTS_DIR%\services\auth-service.p12" ^
    -storepass %PASSWORD% ^
    -file "%CERTS_DIR%\ca\ca.crt" -noprompt

keytool -importcert -alias auth-service ^
    -keystore "%CERTS_DIR%\services\auth-service.p12" ^
    -storepass %PASSWORD% ^
    -file "%CERTS_DIR%\services\auth-service-signed.crt" -noprompt

echo [4/6] Generating Dashboard Service certificate...
REM Generate Dashboard Service certificate
keytool -genkeypair -alias dashboard-service ^
    -keyalg RSA -keysize %KEY_SIZE% ^
    -validity %VALIDITY% ^
    -dname "CN=dashboard-service, OU=Dashboard, O=Auth System, L=City, ST=State, C=US" ^
    -keystore "%CERTS_DIR%\services\dashboard-service.p12" ^
    -storepass %PASSWORD% -keypass %PASSWORD% ^
    -storetype PKCS12 ^
    -ext "SAN=dns:localhost,dns:dashboard-service,ip:127.0.0.1"

keytool -certreq -alias dashboard-service ^
    -keystore "%CERTS_DIR%\services\dashboard-service.p12" ^
    -storepass %PASSWORD% ^
    -file "%CERTS_DIR%\services\dashboard-service.csr"

keytool -gencert -alias ca ^
    -keystore "%CERTS_DIR%\ca\ca.p12" ^
    -storepass %PASSWORD% ^
    -infile "%CERTS_DIR%\services\dashboard-service.csr" ^
    -outfile "%CERTS_DIR%\services\dashboard-service-signed.crt" ^
    -ext "SAN=dns:localhost,dns:dashboard-service,ip:127.0.0.1" ^
    -validity %VALIDITY%

keytool -importcert -alias ca -trustcacerts ^
    -keystore "%CERTS_DIR%\services\dashboard-service.p12" ^
    -storepass %PASSWORD% ^
    -file "%CERTS_DIR%\ca\ca.crt" -noprompt

keytool -importcert -alias dashboard-service ^
    -keystore "%CERTS_DIR%\services\dashboard-service.p12" ^
    -storepass %PASSWORD% ^
    -file "%CERTS_DIR%\services\dashboard-service-signed.crt" -noprompt

echo [5/6] Creating shared truststore...
REM Create truststore with CA certificate
keytool -importcert -alias ca ^
    -keystore "%CERTS_DIR%\services\truststore.p12" ^
    -storepass %PASSWORD% ^
    -file "%CERTS_DIR%\ca\ca.crt" ^
    -storetype PKCS12 -noprompt

echo [6/6] Copying certificates to service resources...
REM Copy to service resources
if not exist "..\api-gateway\src\main\resources\certs" mkdir "..\api-gateway\src\main\resources\certs"
if not exist "..\auth-service\src\main\resources\certs" mkdir "..\auth-service\src\main\resources\certs"
if not exist "..\dashboard-service\src\main\resources\certs" mkdir "..\dashboard-service\src\main\resources\certs"

copy "%CERTS_DIR%\services\gateway.p12" "..\api-gateway\src\main\resources\certs\"
copy "%CERTS_DIR%\services\truststore.p12" "..\api-gateway\src\main\resources\certs\"

copy "%CERTS_DIR%\services\auth-service.p12" "..\auth-service\src\main\resources\certs\"
copy "%CERTS_DIR%\services\truststore.p12" "..\auth-service\src\main\resources\certs\"

copy "%CERTS_DIR%\services\dashboard-service.p12" "..\dashboard-service\src\main\resources\certs\"
copy "%CERTS_DIR%\services\truststore.p12" "..\dashboard-service\src\main\resources\certs\"

echo.
echo ====================================
echo Certificate generation complete!
echo ====================================
echo.
echo Generated files:
echo   - CA certificate: %CERTS_DIR%\ca\ca.crt
echo   - Gateway keystore: %CERTS_DIR%\services\gateway.p12
echo   - Auth Service keystore: %CERTS_DIR%\services\auth-service.p12
echo   - Dashboard Service keystore: %CERTS_DIR%\services\dashboard-service.p12
echo   - Shared truststore: %CERTS_DIR%\services\truststore.p12
echo.
echo Password for all keystores: %PASSWORD%
echo.
pause
