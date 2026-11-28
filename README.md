# Banking System & ATM Simulator (Java)

A console-based banking system and ATM simulation built in **Java**, structured into separate classes by responsibility.

## Key Features
- **Bank Menu & Personal Session**: Open accounts, search or list bank accounts from the main bank menu, and access a personal account using a 4-digit PIN (with attempt limits and failed-PIN tracking).
- **Regex & Safe Input Validation**: Validates 4-digit PINs (`^\d{4}$`), account numbers (`^\d{4}-\d{4}$`), account holder names, and payment references, while preventing negative amounts or withdrawals exceeding available balance.
- **Account Types**: `Standard Debit`, `Savings`, and `Payroll` accounts with distinct limits and simulated interest/benefit rates.
- **ATM & Banking Operations**:
  - Check balance and simulated projection
  - Deposit and withdraw cash (including banknote breakdown for $500, $200, $100, and $50)
  - View transaction history and account details
  - Change PIN (enforcing unique PINs across the system)
  - Transfer money between accounts and pay utility bills
  - Open, close, and reopen accounts
- **Persistence & Receipts**: Saves and loads state using `banco_datos.txt` and generates formatted receipts with folio numbers and timestamps.

## Project Structure
- `Main.java`: Main flow, menus, and PIN authentication.
- `TipoCuenta.java`: Account types enum and business rules.
- `ExcepcionesBanco.java`: Custom banking exceptions.
- `CuentaBancaria.java`: Account model, status, PIN, and transaction history.
- `BaseDatosClientes.java`: Client collection and lookup helpers.
- `Validaciones.java`: Safe console input and regex validators.
- `PersistenciaBanco.java`: File persistence and receipt generation.
- `OperacionesCajero.java`: ATM and banking operations logic.

## Build and Run
```bash
javac *.java
java Main
