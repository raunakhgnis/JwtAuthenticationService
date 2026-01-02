# mTLS Certificate Directory

This directory contains scripts to generate mTLS certificates for secure service-to-service communication.

## Files

- `generate-certs.bat` - Windows batch script
- `generate-certs.sh` - Linux/Mac shell script

## Generated Structure

After running the script:

```
certs/
├── ca/
│   ├── ca.p12          # CA keystore
│   └── ca.crt          # CA certificate (PEM)
├── services/
│   ├── gateway.p12           # API Gateway keystore
│   ├── auth-service.p12      # Auth Service keystore
│   ├── dashboard-service.p12 # Dashboard Service keystore
│   └── truststore.p12        # Shared truststore (contains CA)
```

## Usage

### Windows
```cmd
cd certs
generate-certs.bat
```

### Linux/Mac
```bash
cd certs
chmod +x generate-certs.sh
./generate-certs.sh
```

## Security Notes

1. **Password**: Default password is `changeit` - change for production!
2. **Validity**: Certificates valid for 365 days
3. **Key Size**: 2048-bit RSA keys
4. **Trust Model**: All services trust the internal CA

## mTLS Flow

```
┌─────────────┐    mTLS    ┌─────────────────┐
│ API Gateway │◄──────────►│  Auth Service   │
│ gateway.p12 │            │ auth-service.p12│
└──────┬──────┘            └─────────────────┘
       │ mTLS
       ▼
┌─────────────────────┐
│  Dashboard Service  │
│dashboard-service.p12│
└─────────────────────┘
       ▲
       │ All services trust
       │
┌─────────────────────┐
│  truststore.p12     │
│  (contains ca.crt)  │
└─────────────────────┘
```
