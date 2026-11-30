# Electricity Bill Estimator

An Android mobile application developed using Java in Android Studio to calculate monthly electricity bills based on electricity consumption and rebate percentages.

## About the Project

The Electricity Bill Estimator helps users estimate their monthly electricity expenses by entering their electricity consumption in kilowatt-hours (kWh) and selecting a rebate percentage.

The application calculates electricity charges using a progressive tariff system and stores bill records locally using an SQLite database.

## Features

- **Electricity Bill Calculation** – Calculate electricity charges based on monthly electricity consumption.
- **Month Selection** – Select the month for each electricity bill record.
- **Progressive Tariff Calculation** – Calculate charges using different electricity consumption rate tiers.
- **Rebate Selection** – Apply a rebate ranging from 0% to 5%.
- **Bill History** – View previously saved electricity bills.
- **Bill Details** – View the details of individual bill records.
- **Edit Bill Records** – Update previously saved electricity bill information.
- **Delete Bill Records** – Delete unwanted bill records.
- **About Page** – Display application information, student details and a clickable GitHub repository link.
- **Local Database** – Store electricity bill records using SQLite.

## Technologies Used

| Technology | Purpose |
|---|---|
| Java | Application programming language |
| Android Studio | Android development environment |
| XML | User interface design |
| SQLite | Local database storage |
| GitHub | Source code management |

## Electricity Tariff Structure

The application uses a progressive electricity tariff calculation:

| Electricity Consumption | Rate (RM/kWh) |
|---|---:|
| First 200 kWh | RM 0.218 |
| Next 100 kWh (201–300) | RM 0.334 |
| Next 300 kWh (301–600) | RM 0.516 |
| Next 400 kWh (601–1000) | RM 0.546 |

The final bill amount is calculated after applying the selected rebate percentage.

**Formula:**

Final Cost = Total Charges − (Total Charges × Rebate Percentage / 100)

## Database

The application uses a local SQLite database to store electricity bill records.

The database stores the following information:

- Bill ID
- Month
- Electricity consumption (kWh)
- Total charges
- Rebate percentage
- Final cost after rebate

Users can view, update and delete their saved bill records through the application.

## Application Screenshots

Add screenshots of your application below to demonstrate its interface and functionality.

| Main Calculator | Bill History |
|---|---|
| Add calculator screenshot here | Add history screenshot here |

| Bill Details | About Application |
|---|---|
| Add details screenshot here | Add about page screenshot here |

## How to Run the Application

1. Clone or download this repository.
2. Open Android Studio.
3. Select **Open** and choose the downloaded project folder.
4. Allow Android Studio to complete the Gradle synchronization.
5. Connect an Android device or start an Android Virtual Device (AVD).
6. Click **Run** to install and launch the application.

## Developer Information

**Name:** Muhammad Haikal bin Riezzel  
**Course:** CS240 – Information Technology  
**Project:** ICT602 Individual Assignment

## Repository

GitHub: https://github.com/haikalriezzel-source/ICT602-individual-

---

*Developed as part of the ICT602 Individual Assignment.*
