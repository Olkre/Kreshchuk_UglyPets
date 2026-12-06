# How to run
1. Add the .env value for the JWT_secret
2. Run the server by running npm start
3. Run the android app


# Feed and voting logic
The feed shows two pets in similar rating.

The voting uses the logic based on ELO system, similar to how chess ratings work. I copied the logic from it.


# File Upload
The expected multi form file upload was complicated to implement on the android side, so I reverted to the base64 approach.
