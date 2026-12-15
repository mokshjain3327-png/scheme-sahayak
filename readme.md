# Scheme Sahayak

Helps citizens find government schemes they may qualify for, and helps officers manage verification.

## Backend (Spring Boot, Java 21)
1. `cd backend`
2. `.\mvnw.cmd spring-boot:run`
3. Check `http://localhost:8080/api/config`
4. Tests: `.\mvnw.cmd test`

## Phases
- [x] Phase 0: skeleton, config, CORS, error format
- [ ] Phase 1: database (Supabase PostgreSQL, Flyway)
- [ ] Phase 2: schemes catalogue
- [ ] Phase 3: eligibility engine
- [ ] Phase 4: applications
- [ ] Phase 5: officer decisions
- [ ] Phase 6: clusters and escalation
- [ ] Phase 7: AI gateway
- [ ] Phase 8: reset and demo data