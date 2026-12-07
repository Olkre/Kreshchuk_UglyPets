# How to run
Server:
1. Inside "/server" Add ".env" file with JWT_secret value of 32 chars, for example "0123456789abcdef0123456789abcdef"
2. Install the npm packages via "npm install"
3. Run the node.js koa server via "npm start"

Android App:
Run the android app via Android Studio. If needed, modify the ApiConfig file to change the server URL. Default value is http://10.0.2.2:3000

Database:
The db is located inside /server/data and it is prefilled with some requests to show how the app would work. The /uploads folder contains demo images.

# Feed and voting logic
The feed shows two pets in similar rating. 

The voting uses the logic based on ELO system, similar to how chess ratings work. I copied the logic from the wikipedia article: https://en.wikipedia.org/wiki/Elo_rating_system#Theory


# File Upload
The expected multi form file upload was complicated to implement on the android side, so I reverted to the base64 approach.


# Requirements notes
Some of the requirements cannot be fulfilled due to differences in the business logic.
1. P3 - GET /api/pets returns all pets, newest first
   - It acts as a comparison call that gets two pets.
2. Android Feed screen
   - I show just the two pets instead. 
3. V1 - One "ugly" vote on any pet
   - The ELO approach requires a match/comparison for a winner, not just a feed with separate entries.
4. V2 / B3 - One vote per user per pet
   - in my ELO version it is implemented as a vote per pair of pets that is enforced on the server level
5. L1 - Leaderboard shows the top 10 by vote count
   - in the ELO version, it uses the smart ranking system instead
6. P1 / B6 - Photo upload as multipart/form-data
   - I use a json with base64 instead. It is simpler, since volley does not natively support. We talked about it on our meeting.



todo:
1. Write what requirements are different and why
2. Add basic data and images for prefilled info
3. Add 'you already rated everyone" call
