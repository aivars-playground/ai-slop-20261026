Imagine one warehouse item with five available units. ⁠ Implement a reservation operation taking a request ID and positive integer quantity. ⁠ It returns whether the reservation succeeded. ⁠

Rules:

Initial stock cannot be negative ⁠
Request IDs cannot be null or blank ⁠
Quantities must be positive ⁠
Insufficient stock returns false without changing inventory ⁠
Invariant: Available stock never becomes negative, and accepted new requests consume exactly their requested units. ⁠

Then the requirement changes mid-interview: ⁠
A caller may retry because it did not receive the first response. ⁠ Repeating the same request ID and quantity must return the original outcome without another deduction. ⁠ Reusing the ID with a different quantity is an error.