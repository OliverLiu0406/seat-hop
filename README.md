# SeatHop

A seat-booking system for fixed-route minibuses. Seats are sold per route
segment, so a seat freed mid-route can be booked by a later passenger.

**Status:** In design. Version 1 is planned for February 2027.

## Roles

- **Passenger:** search trips, book and cancel seats
- **Driver:** view the passenger list and mark boarding
- **Admin:** manage routes, timetables and trips

## Planned stack

Java 21, Spring Boot, MySQL, MyBatis-Plus, Spring Security + JWT,
Docker Compose, GitHub Actions

## License

MIT
