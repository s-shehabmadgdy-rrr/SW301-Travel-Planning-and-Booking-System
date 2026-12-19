
# SW301 – Phase 2
# Travel Planning and Booking System
## UML Sequence Diagrams

**Team:** 118
**Member:** Maya Sameh Aboamer
**Student ID:** 202401080

These sequence diagrams illustrate the interactions between the Traveler, MainWindow, AccountService, DestinationService, DataStore, and Passwords classes during the main account and destination operations.

---

## 1. User Registration Sequence Diagram

This diagram describes the process of creating a new traveler account. It includes input validation, duplicate email checking, password hashing, ID generation, and storing the new traveler.

```mermaid
sequenceDiagram
    actor Traveler
    participant UI as MainWindow
    participant AS as AccountService
    participant DS as DataStore
    participant PW as Passwords

    Traveler->>UI: Click Register traveler
    UI->>Traveler: Request name, email, password
    Traveler->>UI: Enter registration details
    UI->>UI: Execute run(task)
    UI->>AS: register(name, email, pass)

    AS->>AS: Validate input

    alt Invalid input
        AS-->>UI: IllegalArgumentException
        UI->>UI: Catch exception
        UI-->>Traveler: Display error message
    else Valid input
        AS->>DS: Read data.travelers
        DS-->>AS: Traveler collection
        AS->>AS: Check duplicate email

        alt Email already registered
            AS-->>UI: IllegalArgumentException
            UI->>UI: Catch exception
            UI-->>Traveler: Display duplicate email error
        else Email available
            AS->>DS: nextId()
            DS-->>AS: New ID
            AS->>PW: hash(password)
            PW-->>AS: Password hash
            AS->>AS: Create Traveler
            AS->>DS: data.travelers.add(traveler)
            AS-->>UI: Return Traveler

            UI->>UI: Set currentUser
            UI->>UI: Set adminMode = false
            UI-->>Traveler: Display welcome message
            UI->>DS: save()
            UI->>UI: refresh()
        end
    end
```

---

## 2. User Login Sequence Diagram

This diagram illustrates traveler authentication using an email and password. The system searches for the account, compares the email, and verifies the password using the stored password hash.

sequenceDiagram
    actor Traveler
    participant UI as MainWindow
    participant AS as AccountService
    participant DS as DataStore
    participant PW as Passwords

    Traveler->>UI: Click Log in as traveler
    UI->>Traveler: Request email and password
    Traveler->>UI: Enter credentials
    UI->>UI: Execute run(task)
    UI->>AS: login(email, password)

    AS->>AS: Validate input

    alt Invalid input
        AS-->>UI: Throw IllegalArgumentException
        UI->>UI: Catch exception in run()
        UI-->>Traveler: Display login error
    else Valid input
        AS->>DS: Access data.travelers
        DS-->>AS: Traveler collection

        loop For each traveler
            AS->>AS: Compare email addresses

            alt Email matches
                AS->>PW: matches(password, t.passwordHash)
                PW-->>AS: Match result

                alt Password matches
                    AS-->>UI: Return Traveler immediately
                    Note over AS,UI: Method returns and loop stops
                else Password does not match
                    Note over AS: Continue searching
                end
            else Email does not match
                Note over AS: Continue searching
            end
        end

        opt No matching traveler found
            AS-->>UI: Throw IllegalArgumentException
            UI->>UI: Catch exception in run()
            UI-->>Traveler: Display login error
        end

        Note over UI,DS: Successful login only
        UI->>UI: Set currentUser
        UI->>UI: Set adminMode = false
        UI-->>Traveler: Display welcome message
        UI->>DS: save()
        UI->>UI: refresh()
    end


---

## 3. Destination Search Sequence Diagram

This diagram shows how travelers browse available destinations and search for a destination by name. It includes both successful searches and cases where no matching destinations are found.

```mermaid
sequenceDiagram
    actor Traveler
    participant UI as MainWindow
    participant DS as DestinationService
    participant Store as DataStore

    Note over UI,Store: Initial Destinations panel construction

    UI->>DS: search("")
    DS->>Store: Access data.destinations
    Store-->>DS: Destination collection
    DS->>DS: Process empty search query
    DS-->>UI: Return all destinations
    UI->>UI: Display destinations and hotels

    Traveler->>UI: Click Search destinations
    UI->>Traveler: Request destination name
    Traveler->>UI: Enter search term
    UI->>UI: Execute run(task)
    UI->>DS: search(term)

    DS->>DS: Normalize search term
    DS->>Store: Access data.destinations
    Store-->>DS: Destination collection
    DS->>DS: Filter by destination name

    alt Matching destinations found
        DS-->>UI: Return matching destinations
        UI->>UI: Build results text
        UI-->>Traveler: Display search results
    else No matching destinations
        DS-->>UI: Return empty list
        UI-->>Traveler: Display No destinations found
    end

    UI->>Store: save()
    UI->>UI: refresh()
```

---

## Conclusion

The three sequence diagrams represent the main interactions involved in traveler registration, traveler login, and destination searching. They demonstrate how the Swing interface communicates with the service classes and how the application accesses and manages stored data.
