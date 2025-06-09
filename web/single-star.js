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
function handleSingleStarResult(resultData) {
    console.log("handleSingleStarResult: populating single_star table from resultData");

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

    let starNameHeader = jQuery("#starName_header");
    if(resultData['starBirthYear'] == null) {
        starNameHeader.text(resultData['starName'] + " (N/A)");
    }
    else {
        starNameHeader.text(resultData['starName'] + " (" + resultData['starBirthYear'] + ")");
    }

    // Populate the star table
    // Find the empty table body by id "movie_list_table_body"

    let single_starTableBody = jQuery("#single_star_table_body");

    // Concatenate the html tags with resultData jsonObject
    let rowHTML = "";

    if (resultData['starMovies'] == null) {
        rowHTML += "<th>N/A</th>";
        rowHTML += "<th>N/A</th>";
        rowHTML += "<th>N/A</th>";
        rowHTML += "<th>N/A</th>";
    }

    else
    {
        // split the string into an array of "id:name" pairs
        let moviesArray = resultData['starMovies'].split(',,');

        // for each movie split into id and name and create hyperlink
        let movieLinks = moviesArray.map(movie => {
            let [movieId, movieTitle, movieYear, movieDirector] = movie.trim().split('::'); // split each "id:name" pair
            return `<tr><td><a href=single-movie.html?id=${movieId}>${movieTitle}</a></td><td>${movieYear}</td><td>${movieDirector}</td>rowHTML += \`<td><button class="AddToCartButton" data-id="${movieId}" data-title="${movieTitle}">Add</button></td>\`;</tr>`;
        });

        // Join the movieLinks with ", " separator and insert it into the table cell
        let movieLinksString = movieLinks.join();
        rowHTML += `${movieLinksString}`;
    }

    // Append the row created to the table body, which will refresh the page
    single_starTableBody.append(rowHTML);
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
    url: `/api/movie-list/single-star?id=${new URL(window.location.href).searchParams.get('id')}`, // Setting request url, which is mapped by SingleStarServlet in SingleStarServlet.java
    success: (resultData) => handleSingleStarResult(resultData)// Setting callback function to handle data returned successfully by the SingleStarServlet

});