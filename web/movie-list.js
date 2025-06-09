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

    // Populate the movie_list table
    let movie_listTableBodyElement = jQuery("#movie_list_table_body");
    movie_listTableBodyElement.empty();

    // Iterate through resultData
    for (let i = 0; i < resultData.length; i++) {
        // Concatenate the html tags with resultData jsonObject
        let rowHTML = "";
        rowHTML += "<tr>";

        let urlParams = new URLSearchParams(window.location.search);
        let page = parseInt(urlParams.get("page"));
        let numRows = parseInt(urlParams.get("numRows"));
        rowHTML += `<th>${i + 1 + (page - 1) * numRows}</th>`;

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
                return `<a href=movie-list.html?genre=${genreId}&prefix=$&title=&year=&director=&star=&page=1&numRows=10&ratingSort=DESC&titleSort=ASC&sortPriority=rating>${genreName}</a>`;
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
            rowHTML += `<th><button class="AddToCartButton" data-id="${resultData[i]['movieId']}" data-title="${resultData[i]['movieTitle']}">Add</button></th>`;
        }

        rowHTML += "</tr>";

        // Append the row created to the table body, which will refresh the page
        movie_listTableBodyElement.append(rowHTML);
    }

    if (resultData.length === 0) {
        movie_listTableBodyElement.append("<tr><th>N/A</th><th>N/A</th><th>N/A</th><th>N/A</th><th>N/A</th><th>N/A</th><th>N/A</th><th>N/A</th></tr>");
    }
}
// Back to home hyperlink
jQuery(document).ready(function() {
    let link1 = jQuery('<a>', {
        text: 'Home',
        class: 'btn btn-link',
        href: 'home.html'
    });

    jQuery("#HomeButton").append(link1);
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

const urlParams = new URLSearchParams(window.location.search);
let page = parseInt(urlParams.get('page'));
if (page == null || page < 1) {page = 1}

let numRows = parseInt(urlParams.get('numRows'));
if (numRows == null || numRows < 1) {numRows = 1}

$("#pageNumber").val(page)

jQuery.ajax({
    dataType: "json",
    method: "GET",
    url: "api/movie-list?" + "genre=" + urlParams.get('genre') + "&prefix=" + urlParams.get('prefix') + "&query=" + urlParams.get('query') + "&title=" + urlParams.get('title') + "&year=" + urlParams.get('year') + "&director=" + urlParams.get('director') + "&star=" + urlParams.get('star') + "&page=" + page + "&numRows=" + numRows + "&ratingSort=" + urlParams.get('ratingSort') + "&titleSort=" + urlParams.get('titleSort') + "&sortPriority=" + urlParams.get('sortPriority'),
    success: (resultData) => handleMovieListResult(resultData),
});

$("#sortPriority, #ratingSort, #titleSort").change(function () {
    const urlParams = new URLSearchParams(window.location.search);

    let currentRows = parseInt(urlParams.get('numRows'));
    if (currentRows == null || (currentRows !== 10 && currentRows !== 25 && currentRows !== 50 && currentRows !== 100)) {currentRows = 10}

    urlParams.set('page', 1);
    urlParams.set('numRows', currentRows);
    urlParams.set('ratingSort', $("#ratingSort").val())
    urlParams.set('titleSort', $("#titleSort").val())
    urlParams.set('sortPriority', $("#sortPriority").val())

    window.location.search = urlParams.toString();


});

$("#prevPage").click(function () {
    const urlParams = new URLSearchParams(window.location.search);

    let currentRows = parseInt(urlParams.get('numRows'));
    if (currentRows == null || (currentRows !== 10 && currentRows !== 25 && currentRows !== 50 && currentRows !== 100)) {currentRows = 10}

    let currentPage = parseInt(urlParams.get('page'));
    if (currentPage == null || currentPage < 1) {
        currentPage = 1;
    }
    else if (currentPage > 1) {
        currentPage--;
    }

    urlParams.set('page', currentPage);
    urlParams.set('numRows', currentRows);
    window.location.search = urlParams.toString();
});

$("#nextPage").click(function () {
    const urlParams = new URLSearchParams(window.location.search);

    let currentRows = parseInt(urlParams.get('numRows'));
    if (currentRows == null || (currentRows !== 10 && currentRows !== 25 && currentRows !== 50 && currentRows !== 100)) {currentRows = 10}

    let currentPage = parseInt(urlParams.get('page'));
    if (currentPage == null || currentPage < 1) {
        currentPage = 1
    }
    else {
        currentPage++;
    }

    urlParams.set('page', currentPage);
    urlParams.set('numRows', currentRows);
    window.location.search = urlParams.toString();
});

$("#pageNumber").change(function () {
    const urlParams = new URLSearchParams(window.location.search);

    let currentRows = parseInt(urlParams.get('numRows'));
    if (currentRows == null || (currentRows !== 10 && currentRows !== 25 && currentRows !== 50 && currentRows !== 100)) {currentRows = 10}

    let currentPage = parseInt($(this).val());
    if (isNaN(currentPage) || currentPage < 1) currentPage = 1;

    urlParams.set('page', currentPage);
    urlParams.set('numRows', currentRows);
    window.location.search = urlParams.toString();
});

$("#numRows-select").change(function () {
    const urlParams = new URLSearchParams(window.location.search);

    let currentRows = parseInt($("#numRows-select").val());

    urlParams.set('page', 1);
    urlParams.set('numRows', currentRows);
    window.location.search = urlParams.toString();
});

$(document).ready(function() {
    const urlParams = new URLSearchParams(window.location.search);

    let sortPriority = urlParams.get('sortPriority');
    if (sortPriority !== null) {
        $("#sortPriority").val(sortPriority);
    }

    let ratingSort = urlParams.get('ratingSort');
    if (ratingSort !== null) {
        $("#ratingSort").val(ratingSort);
    }

    let titleSort = urlParams.get('titleSort');
    if (titleSort !== null) {
        $("#titleSort").val(titleSort);
    }

    let numRows = urlParams.get('numRows');
    if (numRows !== null) {
        $("#numRows-select").val(numRows);
    }
});