Tool Review
Tools Used

•	Gradle version catalogs kept every version in a single file

•	Room with KSP generated the database code

•	Retrofit and Kotlin serialization handled the web api

•	Coil loads the pictures

•	Logcat was used for debugging network code

•	Git and Github used via android studio provided version control

•	When it came to pushing stuff to github I would forget to add things in multiple files because I was used to VSCode and that’s something I learned the hard way to check after pushing. 
Third party code

The app originally used the Jikan API however it shutdown in October of this year so I had to get an alternative and the alternative was Tenrai, It uses the same JSON format by changing the base URLs. I learned that from this I should probably look further into the API’s before using them as it would’ve saved me so much time. The library setup follows the official android, room, retrofit and coil documentation.

AI use
I used claude to help me with code and with some simple ideas. If claude added anything to the code I would go through and ensure that it worked before moving on usually it was fine but there were times. When it came to prompting I was pretty specific with what I would need done simply giving it a list of what I wanted to add into the app was key.  

 Times claude was wrong
•	It wanted to use coil 3.5.0 this was built with newer Kotlin versions than the project. The fix was simple just go back t coil 3.3.0
•	It also recommended a discontinued API being jikan so when you tried searching nothing appeared. The fix here was just swapping to tenrai

My choice vs Ai suggestions
My choices was how it should be layed out making it clear and easy to read typing the animes by hand the profiles page and the big three along with the colour scheme. The ai suggested more technical stuff such as room for storage the tenrai api and room for storage. 

