/**
 * This example is following frontend and backend separation.
 *
 * Before this .js is loaded, the html skeleton is created.
 *
 * This .js performs two steps:
 *      1. Use jQuery to talk to backend API to get the json data.
 *      2. Populate the data to correct html elements.
 */


/**
 * Handles the data returned by the API, read the jsonObject and populate data into html elements
 * @param resultData jsonObject
 */
function handleMovieListResult(resultData) {
    console.log("handleMovieListResult: populating movie_list table from resultData");

    // Back to home hyperlink
    jQuery(document).ready(function() {
        let link1 = jQuery('<a>', {
            text: 'Home',
            class: 'btn btn-link',
            href: 'home.html'
        });

        jQuery("#HomeButton").append(link1);
    });

    // Populate the movie_list table
    // Find the empty table body by id "movie_list_table_body"
    let movie_listTableBodyElement = jQuery("#movie_list_table_body");

    // Iterate through resultData, no more than 20 entries
    for (let i = 0; i < Math.min(20, resultData.length); i++) {
        // Concatenate the html tags with resultData jsonObject
        let rowHTML = "";
        rowHTML += "<tr>";
        rowHTML += `<th>${i + 1}</th>`;
        // get column data
        rowHTML += `<th><a href=single-movie.html?id=${resultData[i]['movieId']}>${resultData[i]['movieTitle']}</a></th>`;
        rowHTML += `<th>${resultData[i]['movieYear']}</th>`;
        rowHTML += `<th>${resultData[i]['movieDirector']}</th>`;

        // get genres
        if(resultData[i]['movieGenres'] == null) {
            rowHTML += "<th>N/A</th>";
        }

        else {
            // split the string into an array of genres
            let genresArray = resultData[i]['movieGenres'].split(',,');

            // for each genre create hyperlink
            let genreLinks = genresArray.map(genre => {
                return `<a href=movies.html?genre=${genre}>${genre}</a>`;
            });

            // Join the genreLinks with ", " separator and insert it into the table cell
            let genreLinksString = genreLinks.join(', ');
            rowHTML += `<th>${genreLinksString}</th>`;
        }

        // get stars
        if(resultData[i]['movieStars'] == null) {
            rowHTML += "<th>N/A</th>";
        }

        else {
            // split the string into an array of "id::name" pairs separated by ",,"
            let starsArray = resultData[i]['movieStars'].split(',,');

            // for each star split into id and name and create hyperlink
            let starLinks = starsArray.map(star => {
                let [starId, starName] = star.trim().split('::'); // split each "id::name" pair
                return `<a href=single-star.html?id=${starId}>${starName}</a>`;
            });

            // Join the starLinks with ", " separator and insert it into the table cell
            let starLinksString = starLinks.join(', ');
            rowHTML += `<th>${starLinksString}</th>`;
        }

        // get rating
        if (resultData[i]['movieRating'] == null) {
            rowHTML += "<th>N/A</th>";
        }

        else {
            rowHTML += `<th>${resultData[i]['movieRating']}</th>`;
        }

        rowHTML += "</tr>";

        // Append the row created to the table body, which will refresh the page
        movie_listTableBodyElement.append(rowHTML);
    }
}

/**
 * Once this .js is loaded, following scripts will be executed by the browser
 */

// Makes the HTTP GET request and registers on success callback function handleStarResult
jQuery.ajax({
    dataType: "json", // Setting return data type
    method: "GET", // Setting request method
    url: "movie-list?genre=2", // Setting request url, which is mapped by MovieListServlet in MovieListServlet.java
    success: (resultData) => handleMovieListResult(resultData) // Setting callback function to handle data returned successfully by the MovieListServlet
});