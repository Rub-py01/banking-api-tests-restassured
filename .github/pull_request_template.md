## What changed
<!-- Short description of the change -->

## Why
<!-- Problem or behavior this addresses -->

## Checklist
- [ ] New tests are tagged (`smoke`, `regression`, `negative`)
- [ ] Calls go through `BankClient`, assertions stay in the test classes
- [ ] Each test class creates its own customer (no shared demo data)
- [ ] `mvn test "-Dgroups=smoke"` passes locally
