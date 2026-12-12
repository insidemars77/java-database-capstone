# Smart Clinic Management System — Database Schema Design

## 1. Overview

The Smart Clinic Management System uses a hybrid database architecture:

- **MySQL:** Stores structured relational data such as administrators, doctors, patients, and appointments.
- **MongoDB:** Stores prescription documents.

This approach maintains relationships between clinic entities while allowing flexible prescription storage.

## 2. Database Structure

### MySQL Tables

#### 2.1 Admin

Stores administrator account information.

| Column | Data Type | Constraints |
|---|---|---|
| id | BIGINT | Primary Key, Auto Increment |
| username | VARCHAR(100) | NOT NULL, UNIQUE |
| password | VARCHAR(255) | NOT NULL |

**Purpose:**
- Authenticate administrators.
- Manage doctors and patients.
- Manage clinic appointments and operations.

#### 2.2 Doctor

Stores doctor information and availability.

| Column | Data Type | Constraints |
|---|---|---|
| id | BIGINT | Primary Key, Auto Increment |
| name | VARCHAR(150) | NOT NULL |
| specialty | VARCHAR(150) | NOT NULL |
| available_times | — | Element Collection |

**Purpose:**
- Store doctor profiles.
- Maintain doctor specialties.
- Manage available consultation times.

`available_times` can be implemented using a separate collection table through JPA's `@ElementCollection`.

#### 2.3 Patient

Stores patient information.

| Column | Data Type | Constraints |
|---|---|---|
| id | BIGINT | Primary Key, Auto Increment |
| name | VARCHAR(150) | NOT NULL |
| email | VARCHAR(150) | NOT NULL |
| address | VARCHAR(255) | Optional |

**Purpose:**
- Maintain patient records.
- Identify patients during appointment booking.
- Associate patients with appointments.

#### 2.4 Appointment

Stores appointment details and connects doctors with patients.

| Column | Data Type | Constraints |
|---|---|---|
| id | BIGINT | Primary Key, Auto Increment |
| doctor_id | BIGINT | Foreign Key → Doctor(id) |
| patient_id | BIGINT | Foreign Key → Patient(id) |
| appointment_time | DATETIME | NOT NULL |
| duration | INT | NOT NULL |

**Purpose:**
- Schedule appointments.
- Associate patients with doctors.
- Track appointment dates and times.
- Prevent conflicting bookings.

**Relationships:**
- Each appointment belongs to one doctor.
- Each appointment belongs to one patient.
- A doctor can have multiple appointments.
- A patient can have multiple appointments.

The `Appointment` entity also provides a helper method:

`getEndTime()`

This calculates the appointment's ending time using its start time and duration.

### 2.5 Doctor Availability Collection

The doctor's available times can be stored in a separate table generated through JPA.

| Column | Data Type | Constraints |
|---|---|---|
| doctor_id | BIGINT | Foreign Key → Doctor(id) |
| available_time | VARCHAR(100) | NOT NULL |

This table supports multiple availability entries for each doctor.

## 3. MongoDB Collection

### 3.1 Prescription

Stores prescription information as MongoDB documents.

**Collection:** `prescriptions`

| Field | Data Type | Description |
|---|---|---|
| _id | ObjectId | MongoDB document identifier |
| patientName | String | Patient's name |
| medication | String | Prescribed medication |
| appointmentId | String | Associated appointment ID |

**Example Document:**

```json
{
  "_id": "675a1234567890abcdef1234",
  "patientName": "John Doe",
  "medication": "Paracetamol 500mg",
  "appointmentId": "101"
}
```

**Purpose:**
- Store prescription details.
- Associate prescriptions with appointments.
- Support flexible prescription data.

The `Prescription` model uses Spring Data MongoDB's `@Document` annotation.

## 4. Entity Relationships

```text
                 ADMIN
                   |
          Manages clinic data
                   |
       -------------------------
       |                       |
     DOCTOR                  PATIENT
       |                       |
       | 1                   1 |
       |                       |
       +------ APPOINTMENT ----+
                   |
                   |
              PRESCRIPTION
               (MongoDB)
```

**Relationship Summary:**

| Relationship | Type |
|---|---|
| Doctor → Appointment | One-to-Many |
| Patient → Appointment | One-to-Many |
| Appointment → Doctor | Many-to-One |
| Appointment → Patient | Many-to-One |
| Appointment → Prescription | Logical association using appointmentId |

## 5. JPA and MongoDB Annotations

| Annotation | Purpose |
|---|---|
| `@Entity` | Marks a JPA entity |
| `@Id` | Defines the primary key |
| `@GeneratedValue` | Automatically generates primary keys |
| `@Table` | Specifies the database table |
| `@NotNull` | Prevents null values |
| `@ManyToOne` | Defines many-to-one relationships |
| `@OneToMany` | Defines one-to-many relationships |
| `@ElementCollection` | Stores collections of basic values |
| `@Transient` | Excludes a field from JPA persistence |
| `@Document` | Marks a MongoDB document |
| `@MongoId` | Defines a MongoDB document identifier |

## 6. Database Design Considerations

1. Use primary keys to uniquely identify records.
2. Use foreign keys to maintain relational integrity.
3. Store passwords securely using password hashing.
4. Validate incoming data before database operations.
5. Prevent duplicate or overlapping doctor appointments.
6. Use MongoDB for flexible prescription storage.
7. Keep appointment and prescription associations consistent using `appointmentId`.

## 7. Technology Stack

- **Backend:** Java, Spring Boot
- **ORM:** Spring Data JPA / Hibernate
- **Relational Database:** MySQL
- **NoSQL Database:** MongoDB
- **Validation:** Jakarta Bean Validation
- **API Communication:** REST APIs

---

**Conclusion**

The Smart Clinic Management System follows a hybrid database design. MySQL manages structured clinic information and relationships, while MongoDB handles prescription documents. This provides a clear separation of responsibilities and supports maintainable application development.
