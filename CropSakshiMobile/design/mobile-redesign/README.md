# Water Measure mobile redesign

This design direction adapts the Nestham redesign's structure to water operations without copying its healthcare visuals.

## Design system

- **Mood:** calm utility for a daily, operational product.
- **Canvas:** warm paper (`#F7F3EC`) gives long lists and reports visual relief.
- **Primary action:** lagoon teal (`#0F7C82`).
- **Status:** moss for settled items, coral for readings or payments that require attention, gold for administrative context.
- **Type:** Georgia display headings paired with a compact system sans body; headings orient, labels operate.
- **Layout:** one dominant status/action area followed by grouped operational rows. Tiles reflow from one column on phone to two on tablet.

## Web-to-mobile screen coverage

| SMSWeb area | Mobile treatment |
| --- | --- |
| Login, register, reset password | Full-height entry screen with logo, short service message, single focused form and deep-teal action. |
| Home dashboard | Monthly consumption as the visual anchor, then readings due, weekly use, and activity. |
| Water readings and settings | Meter-first list, obvious due state, large record-reading action, compact usage history. |
| Societies, blocks, houses, house detail | Command-center lists with occupancy, billing, consumption and resident context in the row subtitle. |
| Expenses, subscriptions, transactions, balances | Finance workspace with one headline balance, filtered rows, and coral only for overdue values. |
| Users, permissions, groups | Administration surfaces grouped by role and access; no generic button grids. |
| Tasks and scheduler | Today-first operational queue, assignee and deadline visible before secondary metadata. |
| Documents | File list with document type, owner and recency; primary upload action. |
| Profile and settings | Account sections with calm grouped rows, security separated from water and billing configuration. |

## Implemented first slice

The runnable app currently implements the shared shell and representative dashboards for Home, Water, Homes, Billing, Tasks and Management. These establish the tokens, hierarchy, responsive tile behavior, lists, metrics and status treatments to apply as data and navigation are connected.
