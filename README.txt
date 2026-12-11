# cmsc436-app
Food Rating App for CMSC436 (Campus Eats)

A food rating app for the UMD campus. Users sign in, rate food spots with a star rating, the date they ate there, a location pin on a map, and private notes. Their ratings are saved to Firebase and shown on the main page, where the posts persist and you can view the archive of all your ratings.

All 3 of us contributed equally, so 33% each for 3 people. We each did one screen / activity. Here is what each of us did. 

Screen 1 - Login / Sign in - Hao
1) Store accounts remotely - remote data
2) Set up Database 
- username, user_id, password
- user_id, loc_name, lat, long, rating, notes, date
-> Email/password sign in & account creation with Firebase Authentication
-> Set up Firebase Project and database

Screen 2 - Main page - Carlo
- List of user's rated spots, read live from Firebase using database listener
- Settings prompt with two saved preferences for local persistent data
-> 1) light/dark mode setting
-> 2) sound effect setting when a new post is created
- Implemented test banner ad
- MVC: read/write for accounts/posts/settings go through the Model.kt class
   
Screen 3 - Posting Page - Ryan 
- Google Maps, pins for spots
- Personal notes (only this user can view them)
- New GUI Component: RatingBar (5 stars) - Automatically rank the place in the list
- New GUI Component: Calendar View

https://github.com/iDawggo/cmsc436-app
