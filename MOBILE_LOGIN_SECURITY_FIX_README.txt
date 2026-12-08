ASMJ Shoppe – Mobile Login Security Fix

Root cause found in the exact deployed backend source supplied by the user:
SecurityConfig did not permit POST /api/mobile/auth/login or POST /api/mobile/auth/register.
The chain ends with .anyRequest().authenticated(), so a new Android client without a JWT
cannot reach the login endpoint. The login service and response DTO themselves support
ROLE_VENDOR and return a top-level `role` field.

Change:
- Permit only POST /api/mobile/auth/login and POST /api/mobile/auth/register.
- Leave GET /api/mobile/auth/me protected by authentication (bearer JWT).
- No MongoDB account changes and no relaxation of vendor/admin authorization.

Apply:
Replace src/main/java/com/asmj/marketplace/config/SecurityConfig.java with the included file,
commit and deploy to staging/Render. Then test Android login with shop1@asmj.co.in.

Verification:
- Source-level patch and ZIP integrity checked.
- Maven build and live HTTP login were not run here.
- This is a full backend source ZIP based on the supplied deployed source, with the
  SecurityConfig fix applied. Do not deploy to production until staging login is verified.
