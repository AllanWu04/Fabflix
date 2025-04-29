P1----------------

Link to demo video: https://youtu.be/1Zo6QBW62PU

Contributions:

Allan did all of the setup except the Git repository. This includes creating the DB, helping download the AWS, IDE and Tomcat, and helped setting up AWS. Worked on the SingleStarServlet.java, single-star.html, and single-star.js.

Kyle made the Git repository. Created the DB server and with the help of Allan downloaded the IDE and Tomcat. Created the main project structure, including the Tomcat integration, XML files, etc. Worked on MovieListServlet.java, index.html, movie-list.js, SingleMovieServlet.java, single-movie.html, and single-movie.js.

We both helped make the video and worked on frontend visuals.

P2---------------

Link to demo video: https://youtu.be/D2KHPyMuWW4

Contributions:

Allan completed the login, login filter, main page UI, confirmation, shopping cart, and payment.

Kyle completed the extended project 1, pagination, sorting, jumping, session storage. Kyle fixed bugs in shopping cart and payment.

Both Allan and Kyle helped to connect the different pieces.

Using LIKE in MySQL:

In our MovieListServlet, we make queries to our MySQL database that use the 'LIKE' operator as a result of the following actions:
  - Search fields (Excluding year)
      - Title
      - Director
      - Star
  - Browsing by title (Alpha-numeric characters excluding "*")
    
In all of the search fields, we use the 'LIKE' operator and surround the input field value with wildcards "%" to find results whose columns contain that input substring. Examples: "WHERE m.title LIKE '%foo%'", "WHERE m.director LIKE '%foo%'", "WHERE m.star LIKE '%foo%'". We could not use the 'LIKE' operator for the year search field because it had to be exact as a requirement (The '=' operator was better for exact matching results than the 'LIKE' operator.) 

In our browsing by title query, we used the 'LIKE' operator and put a wildcard "%" after the title prefix letter. Examples: "WHERE m.title LIKE 'A%'", "WHERE m.title LIKE '9%'". We only put the wildcard after the prefix because we want all results starting with that alpha-numeric character. Also, for the "*" option, we used 'REGEXP' to search for titles beginning with non-alpha-numeric characters. Example: "WHERE m.title REGEXP '^[^a-zA-z0-9]'". where the first "^" signifies we are looking at the start of the title, the second "^" signifies not/opposite, and the different intervals within the square brackets are the characters selected to be ignored (in combination with the "^" before them).
