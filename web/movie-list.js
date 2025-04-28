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

    // Iterate through resultData
    for (let i = 0; i < resultData.length; i++) {
        // Concatenate the html tags with resultData jsonObject
        let rowHTML = "";
        rowHTML += "<tr>";
        rowHTML += `<th>${i + 1}</th>`;
        // get column data
        rowHTML += `<th><a href=single-movie.html?id=${resultData[i]['movieId']}>${resultData[i]['movieTitle']}</a></th>`;
        rowHTML += `<th>${resultData[i]['movieYear']}</th>`;
        rowHTML += `<th>${resultData[i]['movieDirector']}</th>`;

        // get genres
        if (resultData[i]['movieGenres'] == null) {
            rowHTML += "<th>N/A</th>";
        } else {
            // split the string into an array of genres
            let genresArray = resultData[i]['movieGenres'].split(',,');

            // for each genre create hyperlink
            let genreLinks = genresArray.map(genre => {
                let [genreId, genreName] = genre.trim().split('::'); // split each "id::name" pair
                return `<a href=movie-list.html?genre=${genreId}>${genreName}</a>`;
            });

            // Join the genreLinks with ", " separator and insert it into the table cell
            let genreLinksString = genreLinks.join(', ');
            rowHTML += `<th>${genreLinksString}</th>`;
        }

        // get stars
        if (resultData[i]['movieStars'] == null) {
            rowHTML += "<th>N/A</th>";
        } else {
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
        } else {
            rowHTML += `<th>${resultData[i]['movieRating']}</th>`;
        }

        if(resultData.length === 0) {
            rowHTML += "<th>N/A</th>";
        }
        else {
            console.log(resultData[i]['movieTitle']);
            rowHTML += `<th><button class="AddToCartButton" data-id="${resultData[i]['movieId']}" data-title="${resultData[i]['movieTitle']}">Add</button></th>`;
        }

        rowHTML += "</tr>";

        // Append the row created to the table body, which will refresh the page
        movie_listTableBodyElement.append(rowHTML);
    }

    if (resultData.length === 0) {
        movie_listTableBodyElement.append("<tr><th>N/A</th><th>N/A</th><th>N/A</th><th>N/A</th><th>N/A</th><th>N/A</th><th>N/A</th></tr>");
    }
}

$(document).on('click', '.AddToCartButton', function() {
    let movieId = $(this).data('id');
    let movieTitle = $(this).data('title');

    $.ajax({
        type: "POST",
        url: "api/checkout",
        data: {
            movieId: movieId,
            modify: "add"
        },
        success: function() {
            let successMessage = "\"" + movieTitle + "\" added to cart.";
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

const urlParams = new URLSearchParams(window.location.search);
let page = urlParams.get('page');
if (page == null || page < 1) {page = 1}

let numRows = urlParams.get('numRows');
if (numRows == null || numRows < 1) {numRows = 10}

jQuery.ajax({
    dataType: "json",
    method: "GET",
    url: "movie-list?" + "genre=" + urlParams.get('genre') + "&prefix=" + urlParams.get('prefix') + "&title=" + urlParams.get('title') + "&year=" + urlParams.get('year') + "&director=" + urlParams.get('director') + "&star=" + urlParams.get('star') + "&page=" + page + "&numRows=" + numRows + "&ratingSort=" + urlParams.get('ratingSort') + "&titleSort=" + urlParams.get('titleSort') + "&sortPriority=" + urlParams.get('sortPriority'),
    success: (resultData) => handleMovieListResult(resultData)
});

$("#prevPage").click(function () {
    if (page > 1) {
        page--;
        $("#pageNumber").val(page);

        jQuery.ajax({
            dataType: "json",
            method: "GET",
            url: "movie-list?" + "genre=" + urlParams.get('genre') + "&prefix=" + urlParams.get('prefix') + "&title=" + urlParams.get('title') + "&year=" + urlParams.get('year') + "&director=" + urlParams.get('director') + "&star=" + urlParams.get('star') + "&page=" + page + "&numRows=" + numRows + "&ratingSort=" + urlParams.get('ratingSort') + "&titleSort=" + urlParams.get('titleSort') + "&sortPriority=" + urlParams.get('sortPriority'),
            success: (resultData) => handleMovieListResult(resultData)
        });
    }
});

$("#nextPage").click(function () {
    page++;
    $("#pageNumber").val(page);

    jQuery.ajax({
        dataType: "json",
        method: "GET",
        url: "movie-list?" + "genre=" + urlParams.get('genre') + "&prefix=" + urlParams.get('prefix') + "&title=" + urlParams.get('title') + "&year=" + urlParams.get('year') + "&director=" + urlParams.get('director') + "&star=" + urlParams.get('star') + "&page=" + page + "&numRows=" + numRows + "&ratingSort=" + urlParams.get('ratingSort') + "&titleSort=" + urlParams.get('titleSort') + "&sortPriority=" + urlParams.get('sortPriority'),
        success: (resultData) => handleMovieListResult(resultData)
    });
});

$("#pageNumber").change(function () {
    page = parseInt($(this).val());
    if (page < 1) page = 1;

    jQuery.ajax({
        dataType: "json",
        method: "GET",
        url: "movie-list?" + "genre=" + urlParams.get('genre') + "&prefix=" + urlParams.get('prefix') + "&title=" + urlParams.get('title') + "&year=" + urlParams.get('year') + "&director=" + urlParams.get('director') + "&star=" + urlParams.get('star') + "&page=" + page + "&numRows=" + numRows + "&ratingSort=" + urlParams.get('ratingSort') + "&titleSort=" + urlParams.get('titleSort') + "&sortPriority=" + urlParams.get('sortPriority'),
        success: (resultData) => handleMovieListResult(resultData)
    });
});

$(".result-size").click(function () {
    numRows = parseInt($(this).data("size"));
    page = 1;
    $("#pageNumber").val(page);

    jQuery.ajax({
        dataType: "json",
        method: "GET",
        url: "movie-list?" + "genre=" + urlParams.get('genre') + "&prefix=" + urlParams.get('prefix') + "&title=" + urlParams.get('title') + "&year=" + urlParams.get('year') + "&director=" + urlParams.get('director') + "&star=" + urlParams.get('star') + "&page=" + page + "&numRows=" + numRows + "&ratingSort=" + urlParams.get('ratingSort') + "&titleSort=" + urlParams.get('titleSort') + "&sortPriority=" + urlParams.get('sortPriority'),
        success: (resultData) => handleMovieListResult(resultData)
    });
});