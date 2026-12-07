# 📋 Project Backlog – Spring Project Training

This backlog tracks the key features and tasks for implementing JWT authentication in the project.  
Statuses follow the legend below and are updated as development progresses.

---

## 📌 Legend – Task Status

- ✅ **Done** – Task completed
- 🚧 **In Progress** – Task actively being worked on
- 🕓 **To Do** – Task not yet started
- 🔥 **High Priority** – Critical feature or urgent fix

---

## 🚀 Epic 1 – Authentication

| Task                    | Priority | Status |  Assignee   | Finish Date | Notes                                                                      |
| ----------------------- | :------: | :----: | :---------: | ----------- | -------------------------------------------------------------------------- |
| Authentication with JWT |    🔥    |   ✅   | _Hasintsoa_ | 2026-12-03  | Implement signing with `KeyPair`                                           |
| Simple Refresh Token    |    🔥    |   🕓   | _Hasintsoa_ |             | Store refresh token in database                                            |
| Revoke Token            |    🔥    |   🕓   | _Hasintsoa_ |             | Mark revoked tokens in database when `logout`                              |
| Login Attempts Tracking |    🔥    |   🕓   | _Hasintsoa_ |             | Use Redis to store & check login attempts and `lock` user after n attempts |
| 2FA Authentication      |    🔥    |   🕓   | _Hasintsoa_ |             | Send Mail to verify user's account AND enable user                         |
| Password Recovery       |    🔥    |   🕓   | _Hasintsoa_ |             | Send Mail to reset user's password (no bundle)                             |
| Update Profile User     |    🔥    |   🕓   | _Hasintsoa_ |             | Update FullName and phone of the user                                      |
| OAuth2 Social Login     |    🔥    |   🕓   | _Hasintsoa_ |             | Use `Google` and `Github` to perform Social login Authentication           |

---
