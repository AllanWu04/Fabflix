P1----------------

Link to demo video: https://youtu.be/1Zo6QBW62PU

Contributions:

Allan did all of the setup except the Git repository. This includes creating the DB, helping download the AWS, IDE and Tomcat, and helped setting up AWS. Worked on the movies.SingleStarServlet.java, single-star.html, and single-star.js.

Kyle made the Git repository. Created the DB server and with the help of Allan downloaded the IDE and Tomcat. Created the main project structure, including the Tomcat integration, XML files, etc. Worked on movies.MovieListServlet.java, index.html, movie-list.js, movies.SingleMovieServlet.java, single-movie.html, and single-movie.js.

We both helped make the video and worked on frontend visuals.

P2---------------

Link to demo video: https://youtu.be/D2KHPyMuWW4

Contributions:

Allan completed the login, login filter, main page UI, confirmation, shopping cart, and payment.

Kyle completed the extended project 1, pagination, sorting, jumping, session storage. Kyle fixed bugs in shopping cart and payment.

Both Allan and Kyle helped to connect the different pieces.

Using LIKE in MySQL:

In our movies.MovieListServlet, we make queries to our MySQL database that use the 'LIKE' operator as a result of the following actions:
  - Search fields (Excluding year)
      - Title
      - Director
      - Star
  - Browsing by title (Alpha-numeric characters excluding "*")
    
In all of the search fields, we use the 'LIKE' operator and surround the input field value with wildcards "%" to find results whose columns contain that input substring. Examples: "WHERE m.title LIKE '%foo%'", "WHERE m.director LIKE '%foo%'", "WHERE m.star LIKE '%foo%'". We could not use the 'LIKE' operator for the year search field because it had to be exact as a requirement (The '=' operator was better for exact matching results than the 'LIKE' operator.) 

In our browsing by title query, we used the 'LIKE' operator and put a wildcard "%" after the title prefix letter. Examples: "WHERE m.title LIKE 'A%'", "WHERE m.title LIKE '9%'". We only put the wildcard after the prefix because we want all results starting with that alpha-numeric character. Also, for the "*" option, we used 'REGEXP' to search for titles beginning with non-alpha-numeric characters. Example: "WHERE m.title REGEXP '^[^a-zA-z0-9]'". where the first "^" signifies we are looking at the start of the title, the second "^" signifies not/opposite, and the different intervals within the square brackets are the characters selected to be ignored (in combination with the "^" before them).

P3----------------

Link to demo video: https://youtu.be/lZs-6tnfqsg

Files with PreparedStatement:

[movies.AddMovieServlet.java](https://github.com/uci-jherold2-2025spring-cs122b/2025-spring-cs-122b-fabflix-and-chill/blob/main/src/AddMovieServlet.java)  
[movies.AddStarServlet.java](https://github.com/uci-jherold2-2025spring-cs122b/2025-spring-cs-122b-fabflix-and-chill/blob/main/src/AddStarServlet.java)  
[movies.CheckoutServlet.java](https://github.com/uci-jherold2-2025spring-cs122b/2025-spring-cs-122b-fabflix-and-chill/blob/main/src/CheckoutServlet.java)  
[movies.ConfirmationServlet.java](https://github.com/uci-jherold2-2025spring-cs122b/2025-spring-cs-122b-fabflix-and-chill/blob/main/src/ConfirmationServlet.java)  
[movies.DashboardLoginServlet.java](https://github.com/uci-jherold2-2025spring-cs122b/2025-spring-cs-122b-fabflix-and-chill/blob/main/src/DashboardLoginServlet.java)  
[login.LoginServlet.java](https://github.com/uci-jherold2-2025spring-cs122b/2025-spring-cs-122b-fabflix-and-chill/blob/main/src/LoginServlet.java)  
[movies.MovieListServlet.java](https://github.com/uci-jherold2-2025spring-cs122b/2025-spring-cs-122b-fabflix-and-chill/blob/main/src/MovieListServlet.java)  
[movies.PaymentServlet.java](https://github.com/uci-jherold2-2025spring-cs122b/2025-spring-cs-122b-fabflix-and-chill/blob/main/src/PaymentServlet.java)  
[movies.SingleMovieServlet.java](https://github.com/uci-jherold2-2025spring-cs122b/2025-spring-cs-122b-fabflix-and-chill/blob/main/src/SingleMovieServlet.java)  
[movies.SingleStarServlet.java](https://github.com/uci-jherold2-2025spring-cs122b/2025-spring-cs-122b-fabflix-and-chill/blob/main/src/SingleStarServlet.java)  

INCONSISTENCY REPORT:

******* movieParser Data *******

Number of Movies - 12062  
Number of Genres - 124  
Number of Movies in Genres - 9817  
Errors - 26  
	ERROR: "<year>19yy</year>"  
	ERROR: "<t></t>"  
	ERROR: "<year>19yy</year>"  
	ERROR: "<t></t>"  
	ERROR: "<year>199x</year>"  
	ERROR: "<year>199x</year>"  
	ERROR: "<t></t>"  
	ERROR: "<cat></cat>"  
	ERROR: "<cat></cat>"  
	ERROR: "<cat></cat>"  
	ERROR: "<t></t>"  
	ERROR: "<t></t>"  
	ERROR: "<year>199x</year>"  
	ERROR: "<year>199x</year>"  
	ERROR: "<year>196x</year>"  
	ERROR: "<year>19yy</year>"  
	ERROR: "<year>19yy</year>"  
	ERROR: "<t> </t>"  
	ERROR: "<year>19yy</year>"  
	ERROR: "<t></t>"  
	ERROR: "<year>199x</year>"  
	ERROR: "<t></t>"  
	ERROR: "<year>19yy</year>"  
	ERROR: "<year>19yy</year>"  
	ERROR: "<year>19yy</year>"  
	ERROR: "<year>19yy</year>"  

********************************
******* starParser Data *******

Number of Stars - 17545  
Number of Stars in Movies - 46541  
Errors - 3  
	ERROR: <a>""</a>  
	ERROR: <a>""</a>  
	ERROR: <a>""</a>  

*******************************
Movies | in: 12062 dup: 0 fail: 0  
Genres | in: 108 dup: 16 fail: 0  
Stars | in: 17545 dup: 0 fail: 0  
GenresInMovies | in: 9817 dup: 0 fail: 0  
StarInMovies | in: 15269 dup: 24830 fail: 0  
Total rows inserted: 54801  
Total duplicate rows: 24846  
Total failed insertions: 0  

XML Parser Optimizations:

We decided to use the SAX XML movies.parser. 

One optimization we made was sanitizing the parsed data while reading the file. This reduced the number of times we needed to read the data and got rid of bad data. Compared to the method offered in class, where the data is first parsed, then stored, and finally sanitized, we combined these steps into one.

Our second optimization was using a HashSet to store the data. Using a HashSet would help reduce the number of duplicates from the XML files. By doing this, we do not need to insert as many rows, making our data insertion quicker.

Lastly, we optimized our parsing by using multi-threading. There were two threads, each reading an XML file, parsing the data, and inserting the Movies or Stars. Once these threads finished, three more threads (dependent on the Movies and Stars data) began to insert Genres, stars_in_movies, and movies_in_genres. By using multi-threading, independent steps such as parsing and inserting some data happen concurrently, reducing runtime.

Contributions:

Kyle did the XML movies.parser, some of the PreparedStatements, set up HTTPS, and fixed some database schema.

Allan did the dashboard, password encryption, some of the PreparedStatements, wrote MYSQL Procedures, and recaptcha.

P4----------------

Link to demo video: https://youtu.be/suAMLeX-0zM

Contributions:

Allan Wu: 

Did Task 2-4; Ensured servlets used jdbc pooling, created Master/Slave instances, created load balancer with writing operations done only by master instance.

Kyle Yee: 

Did Task1 and extra credit. This entails doing the full text search, autocomplete, and fuzzy search. Also added files to master and slave instances.

Connection Pooling:

Include the filename/path of all code/configuration files in GitHub of using JDBC Connection Pooling.
	
[context.xml](https://github.com/uci-jherold2-2025spring-cs122b/2025-spring-cs-122b-fabflix-and-chill/blob/main/web/META-INF/context.xml)  
[movies.AddMovieServlet.java](https://github.com/uci-jherold2-2025spring-cs122b/2025-spring-cs-122b-fabflix-and-chill/blob/main/src/AddMovieServlet.java)  
[movies.AddStarServlet.java](https://github.com/uci-jherold2-2025spring-cs122b/2025-spring-cs-122b-fabflix-and-chill/blob/main/src/AddStarServlet.java)  
[movies.CheckoutServlet.java](https://github.com/uci-jherold2-2025spring-cs122b/2025-spring-cs-122b-fabflix-and-chill/blob/main/src/CheckoutServlet.java)  
[movies.ConfirmationServlet.java](https://github.com/uci-jherold2-2025spring-cs122b/2025-spring-cs-122b-fabflix-and-chill/blob/main/src/ConfirmationServlet.java)  
[movies.DashboardLoginServlet.java](https://github.com/uci-jherold2-2025spring-cs122b/2025-spring-cs-122b-fabflix-and-chill/blob/main/src/DashboardLoginServlet.java)  
[movies.HomeServlet.java](https://github.com/uci-jherold2-2025spring-cs122b/2025-spring-cs-122b-fabflix-and-chill/blob/main/src/HomeServlet.java)   [login.LoginServlet.java](https://github.com/uci-jherold2-2025spring-cs122b/2025-spring-cs-122b-fabflix-and-chill/blob/main/src/LoginServlet.java)  [movies.MetaDataServlet.java](https://github.com/uci-jherold2-2025spring-cs122b/2025-spring-cs-122b-fabflix-and-chill/blob/main/src/MetaDataServlet.java)  
[movies.PaymentServlet.java](https://github.com/uci-jherold2-2025spring-cs122b/2025-spring-cs-122b-fabflix-and-chill/blob/main/src/PaymentServlet.java)  
[movies.SingleMovieServlet.java](https://github.com/uci-jherold2-2025spring-cs122b/2025-spring-cs-122b-fabflix-and-chill/blob/main/src/SingleMovieServlet.java)  
[movies.SingleStarServlet.java](https://github.com/uci-jherold2-2025spring-cs122b/2025-spring-cs-122b-fabflix-and-chill/blob/main/src/SingleStarServlet.java)  
[movies.SuggestionServlet.java](https://github.com/uci-jherold2-2025spring-cs122b/2025-spring-cs-122b-fabflix-and-chill/blob/main/src/SuggestionServlet.java)  

Explain how Connection Pooling is utilized in the Fabflix code.
	
Inside our codebase, we have a context.xml file that has a pre-established pool of database connections. As opening and closing database connections is an expensive operation in terms of consuming resources and efficiency, connection pooling allows for servlets to reuse these connections. This will allow our servlets to smoothly connect to the database.

Explain how Connection Pooling works with two backend SQL.
	
In our Fabflix web-application, we incorporated Master and Slave instances that works for our backend SQL. Each of these SQL backends has its own connection pool that consist of a max of 100 connections. Additionally, the maximum 	number of idle connections allowed is 30. Also, if connections take more than 10,000 ms, then the connection will fail. The Master Instance is in charge of the write operations to our database. The read operations on the other 	hand are decided by the load balancer, randomly selecting between Master or Slave instance. An example of a write operation would be when we are inserting a movie from the employee dashboard since we are inserting a new movie into 	the database. An example of a read operation would be a select query from the database to show movie list.

Master/Slave:

Include the filename/path of all code/configuration files in GitHub of routing queries to Master/Slave SQL.

[movies.AddMovieServlet.java](https://github.com/uci-jherold2-2025spring-cs122b/2025-spring-cs-122b-fabflix-and-chill/blob/main/src/AddMovieServlet.java)  
[movies.AddStarServlet.java](https://github.com/uci-jherold2-2025spring-cs122b/2025-spring-cs-122b-fabflix-and-chill/blob/main/src/AddStarServlet.java)  
[movies.PaymentServlet.java](https://github.com/uci-jherold2-2025spring-cs122b/2025-spring-cs-122b-fabflix-and-chill/blob/main/src/PaymentServlet.java)  

How read/write requests were routed to Master/Slave SQL?
	
For the Master Instance, it has the ability to perform read and write operations through either the local or master connection. For the Slave Instance, when a write operation is initiated, it will utilize the Master connection to perform the operation. The Slave Instance can use either the master or local connection to perform read operations.

Fuzzy Search Extra Credit:
We used the flamingo library and upload the toolkit tar onto our linux ubuntu instances. From there, we followed the libraries instructions and confirmed that the user defined functions were added to our mysql. Once this was confirmed, we were able to change our suggestion query and search query to include our Fulltext search (MATCH AGAINST...), substring search (LIKE...), and the LEDA algorithm (edth(...)). We put all of these into the WHERE clause and linked them with OR, to get suggestions from all of these searches as described in the writeup.
