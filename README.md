# Le Guin’s Burgers — Le Guins Burgare

A self-service kiosk developed by:

- Abhinav Singh
- Gleb Razumnyi — Глеб Разумный
- Levente Lassó
- Moritz Maresch
- Muhammad Ahmed
- Nirmit Chandel
- Thomas Voss

## Who Are We?

Le Guin’s Burgers (_sv_. Le Guins Burgare) is an exciting new burger
joint founded in Växjö.  Named after our late founder Miguel Le Guin, we
aim to revolutionize the fast-food-burger industry.  In this repository
you can find the source code for our state-of-the-art self-service
kiosks!  Our kiosks include a simple-to-use UI, multilingual support, and
more while also containing a full-featured administrator UI for
administering products.

## Features

The Le Guin Burger Kiosk supports the following functionality:

- Dine in or takeout
- Multilingual support
  - Currently has first-class support for English and Swedish, but can be
    easily extended to even more languages
  - Includes proper formatting of numbers (e.g. 1,234,567.89 vs
    1.234.567,89)
- Navigate categories
- Navigate items within a category
- View item details, a picture, description, price, and dietary
  requirements
- Add products to your cart
  - Includes a slight delay to avoid over-adding to the cart
- Tracking of item stocks, to avoid overselling
- View your cart
  - The quantity of each item can be edited in the meantime
- Pay with either cash or card!
- Call for support from an employee
  - Plays music!
  - Sends the staff an informational email
- Sends the order to restaurant staff via email

The Le Guin Burger Kiosk also has a built-in administrator UI for
handling your product listing!  It supports the following functionality:

- Adding new products and meals
- Editing existing products and meals
- Deleting products and meals
- Password-protected login
  - Credentials are hashed using SHA-256
  - Failed logins have a 1 second delay to avoid brute-force attacks

## Usage Instructions

To run the kiosk, you first need to setup your MySQL database.  The
process of starting the DB server will differ from system-to-system.  The
following example is for Linux Systemd users using MariaDB:

```
$ systemctl start mariadb
```

Once the database is running, you want to run the `create-tables.sql` and
`populate-db.sql` scripts found in `db/`, in that order.  If you’re on a
Linux system using MariaDB you can instead use the `db/setup` script like so:

```
$ # The environment variables are the credentials to your database
$ LEGUIN_USER=thomas LEGUIN_PASSWD=69 ./db/setup
```

If you cannot use the above script for whatever reason, you will want to
login to your database server and run the following code (note that your
specific database may use a slightly different SQL dialect):

```sql
DROP DATABASE IF EXISTS `mydb`;  -- If you have an existing DB
CREATE DATABASE `mydb`;
USE `mydb`;
SOURCE db/create-tables.sql;
SOURCE db/populate-db.sql;
```

Once the database is setup, you want to run the project using Gradle and
the afformentioned environment variables.  You can additionally set the
`LEGUIN_EMAIL_PASSWD` environment variable if you want to enable email
support¹, and `LEGUIN_DB` if you are using a database name that isn’t
`mydb`.

```
$ LEGUIN_USER=thomas                    \
  LEGUIN_PASSWD=69                      \
  LEGUIN_DB=backup-database             \
  LEGUIN_EMAIL_PASSWD=strong-and-secure \
  ./gradlew run
```

The default username and password for the admin interface are ‘admin’ and
‘69’ respectively.

---
¹ The email addresses, host, port, etc. are all hardcoded.

## Directory Structure

```
$ tree -d --gitignore -I gradle
.
├── app
│   └── src
│       └── main
│           ├── java
│           │   └── org
│           │       └── example  # Java source code
│           │           └── ui   # Controllers the UI
│           └── resources
│               ├── audio        # Audio assets
│               ├── fxml         # FXML source code
│               └── images       # Graphical assets
├── db                           # Database scripts
│   └── misc                     # Miscellaneous DB documents
└── misc                         # Miscellaneous documents
```
