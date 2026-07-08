# Test Cases — BookStore API

| SL No | Test Case Title |
|-------|------------------|
| 1 | Verify Get All Books Returns HTTP 200 |
| 2 | Verify Books List Is Not Empty |
| 3 | Verify All Books Have Required Fields (ISBN, Title, Author) |
| 4 | Verify Fetching a Single Book by ISBN Returns Matching Title |
| 5 | Verify Invalid ISBN Returns HTTP 400 |
| 6 | Verify Response Content-Type Header Is `application/json` |
| 7 | Verify API Response Time Is Within Acceptable Threshold |
| 8 | Verify Book Field Data Types Are Correct (Schema Validation) |
| 9 | Verify Non-Existent (but Valid-Format) ISBN Returns Proper Error Message |
| 10 | Verify Field Consistency Between Books List and Single Book Endpoint |