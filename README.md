# OrangeHRM

UI, API and database test automation of [OrangeHRM 5.8.1](https://github.com/orangehrm/orangehrm), an open source HR system. The whole
system runs in Docker on your own computer: no shared server, no account to ask for.

**Built with** Java 21, Selenium 4, REST Assured, TestNG, JDBC, Maven, Allure, Log4j 2, Docker Compose.

## Start OrangeHRM

```bash
docker compose up -d --wait     # installs OrangeHRM, about 2 minutes after the download
docker compose down -v          # removes it with its data
```

OrangeHRM is on http://localhost:9090 (Admin / Admin@Test123), the emails it sends are on http://localhost:8025.

## How it is built

```
docker-compose.yml   OrangeHRM, MySQL, a mail server, an LDAP directory and an OpenID provider
src/main/java
  commons            BasePage (Selenium actions and waits), BaseTest (browser), soft assertions, listeners
  pageUIs            locators only
  pageObjects        what a user does, one Allure step per action. OrangeBasePage knows the fields, tables and dialogs all screens share
  api/core           session, CSRF token, request, answer, masking of passwords in the report
  database           reads what was really saved
  utils, pojo        test data, clean-up, mailbox, files
```
