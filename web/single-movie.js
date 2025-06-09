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
function handleSingleMovieResult(resultData) {
    console.log("handleSingleMovieResult: populating single_movie table from resultData");

    // Back to home hyperlink
    jQuery(document).ready(function() {
        let link = jQuery('<a>', {
            text: 'Home',
            class: 'btn btn-link',
            href: 'home.html'
        });

        jQuery("#HomeButton").append(link);
    });

    // Back to movie list hyperlink
    jQuery(document).ready(function() {
        $.ajax({
            url: 'api/param',
            type: 'GET',
            dataType: 'json',
            success: function(response) {
                $('#MovieListButton').on('click', function() {
                    window.location.href = response.url;
                });
            }
        });
    });

    // Checkout hyperlink
    jQuery(document).ready(function() {
        let link = jQuery('<a>', {
            text: 'Checkout',
            class: 'btn btn-link',
            href: 'checkout.html'
        });

        jQuery("#CheckoutButton").append(link);
    });

    let single_movieHeader = jQuery("#movieTitle_header");
    single_movieHeader.text(resultData['movieTitle']);

    // Populate the movie_list table
    // Find the empty table body by id "movie_list_table_body"

    let single_movieTableBody = jQuery("#single_movie_table_body");

    // Concatenate the html tags with resultData jsonObject
    let rowHTML = "";
    rowHTML += "<tr>";

    // get column data
    rowHTML += `<th>${resultData['movieYear']}</th>`;
    rowHTML += `<th>${resultData['movieDirector']}</th>`;

    // get genres
    if(resultData['movieGenres'] == null) {
        rowHTML += "<th>N/A</th>";
    }

    else {
        // split the string into an array of genres
        let genresArray = resultData['movieGenres'].split(',,');

        // for each genre create hyperlink
        let genreLinks = genresArray.map(genre => {
            let [genreId, genreName] = genre.trim().split('::'); // split each "id::name" pair
            return `<a href=movie-list.html?genre=${genreId}&prefix=&title=&year=&director=&star=&page=1&numRows=10&ratingSort=DESC&titleSort=ASC&sortPriority=rating>${genreName}</a>`;
        });

        // Join the genreLinks with ", " separator and insert it into the table cell
        let genreLinksString = genreLinks.join(', ');
        rowHTML += `<th>${genreLinksString}</th>`;
    }

    // get all stars
    if(resultData['movieStars'] == null) {
        rowHTML += "<th>N/A</th>";
    }

    else {
        // split the string into an array of "id:name" pairs
        let starsArray = resultData['movieStars'].split(',,');

        // for each star split into id and name and create hyperlink
        let starLinks = starsArray.map(star => {
            let [starId, starName] = star.trim().split('::'); // split each "id:name" pair
            return `<a href=single-star.html?id=${starId}>${starName}</a>`;
        });

        // Join the starLinks with ", " separator and insert it into the table cell
        let starLinksString = starLinks.join(', ');
        rowHTML += `<th>${starLinksString}</th>`;
    }

    // get rating
    if (resultData['movieRating'] == null) {
        rowHTML += "<th>N/A</th>";
    }

    else {
        rowHTML += `<th>${resultData['movieRating']}</th>`;
    }

    if(resultData.length === 0) {
        rowHTML += "<th>N/A</th>";
    }

    else {
        rowHTML += `<th><button class="AddToCartButton" data-id="${resultData['movieId']}" data-title="${resultData['movieTitle']}">Add</button></th>`;
    }

    rowHTML += "</tr>";

    // Append the row created to the table body, which will refresh the page
    single_movieTableBody.append(rowHTML);
}

$(document).on('click', '.AddToCartButton', function() {
    let movieId = $(this).data('id');
    let movieTitle = $(this).data('title');

    $.ajax({
        type: "POST",
        url: "api/checkout",
        data: {
            movieId: movieId,
            action: "add"
        },
        success: function() {
            let successMessage = "Successfully added \"" + movieTitle + "\" to cart.";
            displayMessage(successMessage, "success");
        },
        error: function() {
            let errorMessage = "Failed to add \"" + movieTitle + "\" to cart.";
            displayMessage(errorMessage, "error");
        }
    });
});

function displayMessage(message, type) {
    let messageContainer = $("#messageContainer");

    messageContainer.text(message);

    if (type === "success") {
        messageContainer.css("color", "green");
    } else {
        messageContainer.css("color", "red");
    }

    messageContainer.fadeIn(500).delay(3000).fadeOut(500);
}

/**
 * Once this .js is loaded, following scripts will be executed by the browser
 */
// Makes the HTTP GET request and registers on success callback function handleSingleMovieResult
jQuery.ajax({
    dataType: "json", // Setting return data type
    method: "GET", // Setting request method
    url: `api/movie-list/single-movie?id=${new URL(window.location.href).searchParams.get('id')}`, // Setting request url, which is mapped by SingleMovieServlet in SingleMovieServlet.java
    success: (resultData) => handleSingleMovieResult(resultData)// Setting callback function to handle data returned successfully by the SingleMovieServlet
});