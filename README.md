# MARZ E-Commerce System — Code Refactoring & Exception Handling

## About This Project
This project takes a poorly-structured, single-file e-commerce system (`MarzSystemLegacy.java`) 
and transforms it into a clean, modular, and reliable codebase. Working module by module across 
five core areas — User Authentication, Product Management, Shopping Cart, Order Processing, and 
Payment — we identified and fixed common code smells (missing encapsulation, vague naming, 
duplicate code, magic numbers, mixed responsibility, and global state), then layered in proper 
exception handling so the system fails gracefully instead of crashing. Every stage of this 
transformation is preserved as its own version, so the evolution from messy legacy code to a 
production-ready system is fully traceable.

## Version History

### Phase 1 — Refactoring
- **version 1.0** — Original baseline legacy code, unrefactored.
- **version 1.1** — User Authentication module refactored for clarity and encapsulation.
- **version 1.2** — Product Management module refactored to remove duplicate logic and magic numbers.
- **version 1.3** — Shopping Cart module refactored with proper encapsulation and calculation logic extracted.
- **version 1.4** — Order Processing module refactored with clear status-transition logic.
- **version 1.5** — Payment module refactored with fee/gateway logic cleanly separated.
- **version 2.0** — Milestone: all five modules fully refactored and integrated.

### Phase 2 — Exception Handling
- **version 2.1** — User Authentication now handles invalid input, duplicate accounts, and account lockouts.
- **version 2.2** — Product Management now handles invalid input, unauthorized access, and duplicate products.
- **version 2.3** — Shopping Cart now handles empty-cart, stock, and invalid-quantity errors.
- **version 2.4** — Order Processing now handles missing orders and invalid status transitions.
- **version 2.5** — Payment now handles invalid payments, unauthorized refunds, and missing transactions.
- **version 3.0** — Final release: a fully refactored, exception-safe, integrated MARZ system.

## Team
- Minahil — User Authentication
- Zarnub — Product Management
- Ruwaifa — Shopping Cart
- Ali Zaib — Order Processing & Payment
