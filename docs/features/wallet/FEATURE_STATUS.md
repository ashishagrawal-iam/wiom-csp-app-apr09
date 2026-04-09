---
feature: Wallet
current_version: v5
status: All 8 screens built, repository pattern, debug panel, Devanagari labels
next_version: v6 (API integration — swap MockWalletRepository for RealWalletRepository)
code_path: feature/wallet/
spec_path: docs/features/wallet/ (visual-spec.md + surface-contract.md)
labels: wallet_labels_v1.2_hi_en.json
dependencies: [Foundation]
repository: WalletRepository (interface) → MockWalletRepository (current)
---

## Version History
| Version | What was built |
|---|---|
| v1 | Wallet Home (5 state variants: ACTIVE/HOLD/FROZEN/SETTLING/CLOSED) + WalletRepository + MockWalletRepository + Hilt DI |
| v2 | Wallet Ledger (filter chips, transaction rows, expand detail, pagination) + Deposit Details (balance, devices, cash_status pills) |
| v3 | Withdraw flow (6-step: amount → confirm → success → failure) + Transfer to Deposit flow |
| v4 | Bank Account (card, empty state, add/replace/deactivate) + Admin permission variant |
| v5 | Debug panel (state/role/bank/balance/CTA toggles + event triggers), Devanagari labels |

## Architecture
- WalletRepository interface: 8 operations (getWalletHome, getLedger, getDeposit, getBankAccount, withdraw, addBankAccount, deactivateBankAccount, transferToDeposit)
- MockWalletRepository: debug overrides for all state permutations
- Single WalletViewModel: manages all 8 screen states + 4 flow states
- All ViewModels scoped to wallet nav graph (shared instance)

## Known Issues
- Surface contract audit pending — field names may not match SC v1.2 exactly
- Some wallet screens may have Roman Hindi remnants in mock repository (server-simulated strings)
- NetBox module needs same repository pattern refactor

## Next Session — API Integration (v6)
1. Create RealWalletRepository implementing WalletRepository interface
2. Map API responses to existing WalletModels
3. Change one Hilt binding in WalletRepositoryModule
4. ViewModel and UI stay unchanged
