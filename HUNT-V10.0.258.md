# Diamond Hunt 10.0.262

The new online pool uses separate, non-transferable game points. It starts each account at 1,000. Existing recharge, gifts, older Hunt balances and device practice balances are untouched. Old game clients remain separate.

Deploy the callable diamondHunt258 and scheduled huntDaily258 together before releasing the Android update. No deployment is included in this archive. The schedule runs every minute and can incur Firebase charges. Test transaction contention, the scheduler, authorization and latency against staging before enabling production.

All live rooms share 27-second rounds. Entries close after 20 seconds and a 7-second animation runs before settlement. Round podiums show the three largest awards with profile pictures. Other players see only their own individual result. The server randomly chooses one of eight animals with equal probability. Each round accepts up to 100 distinct accounts. Refund the entire round when fewer than two accounts participate or nobody selected the drawn animal. Otherwise deduct 10% rounded down. Reserve half of this fee rounded down for daily gifts. Record the rest in the admin ledger. Divide the remaining pool proportionally by each player's amount on the drawn animal. Distribute whole-point remainders by fractional share. No fixed payout multiplier applies online.

Rank up to 50 players by daily game points played excluding refunds, then wins, then account ID. After midnight India time, apply weights 5 through 1 to the first five ranks and automatically credit the funded bonuses to game balances. Small prize pools can yield equal or zero awards. Admin claims expose today's and yesterday's owner shares. They are ledger entries only. No cash-out, purchase or recharge connection is provided.

The history view shows up to 50 completed draws. Earlier draws lack participation data. My rounds shows up to 50 personal receipts. Gift history holds 30 credits.
