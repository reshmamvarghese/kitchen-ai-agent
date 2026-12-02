

\# Project Decisions



\## 2026-11-30



1\. WhatsApp is the only customer ordering channel.

&#x20;  Reason: Keep the ordering experience simple for travellers.



2\. Spring Boot is the backend framework.

&#x20;  Reason: Reuse Java development experience and build a maintainable REST API.



3\. H2 is used for local development.

&#x20;  Reason: Avoid external database setup during initial development.



4\. PostgreSQL is planned for production.

&#x20;  Reason: Use a persistent relational database in deployment.



5\. Telegram is used for kitchen alerts.

&#x20;  Reason: Enable real-time kitchen notifications while developing locally.



6\. Kitchen alerts are triggered only after successful payment.

&#x20;  Reason: Prevent unpaid orders from entering kitchen preparation.



7\. Food is handed over outside SMVT, Banaswadi and KR Puram.

&#x20;  Reason: Railway rules do not permit our planned delivery inside the stations.



8\. Razorpay Payment Links are planned for customer payments.

&#x20;  Reason: Support advance payment before order confirmation.



9\. Refund and cancellation rules are deferred.

&#x20;  Reason: Business policy has not yet been decided.


## 2026-12-02

10. Bruno selected as the API testing tool.
    Reason: Local collection storage, Git integration and suitability for REST API testing.

11. Telegram bot configured for internal kitchen notifications.
    Reason: Notify the kitchen team about successfully paid orders.

12. Telegram notifications will be triggered only after the backend confirms successful payment.
    Reason: Prevent unpaid orders from being treated as confirmed orders.

13. Telegram bot token and group Chat ID will be stored in local environment variables.
    Reason: Keep credentials and private configuration out of GitHub.




