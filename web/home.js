let search_form = $("#search_form");

function handleGenreResult(resultData) {
    let genreLinks = $("#genres"); // grab the div where you want to insert links

    resultData.forEach(genre => {
        let glink = `<a href="movie-list.html?genre=${genre['genreId']}&prefix=&title=&year=&director=&star=&page=1&numRows=10&ratingSort=DESC&titleSort=ASC&sortPriority=rating" style="margin-right: 10px;">${genre['genreName']}</a>`;
        genreLinks.append(glink);
    });
}

function createTitleResult(){
    let titleLinks = jQuery("#titles");
    let chars = "ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789*"
    for (let i = 0; i < chars.length; i++){
        let char = chars[i];
        let link = `<a href="movie-list.html?genre=&prefix=${char}&title=&year=&director=&star=&page=1&numRows=10&ratingSort=DESC&titleSort=ASC&sortPriority=rating" style="margin-right: 10px;"> ${char}</a>`;
        titleLinks.append(link);
    }
}

function submitSearchForm(formSubmitEvent) {
    console.log("Submitting search form");
    formSubmitEvent.preventDefault(); // Stop normal form submission

    var queryString = $("#search_form").serialize();
    window.location.href = "movie-list.html?genre=&prefix=&" + queryString + "&page=1&numRows=10&ratingSort=DESC&titleSort=ASC&sortPriority=rating";
}

// Checkout hyperlink
jQuery(document).ready(function() {
    let link = jQuery('<a>', {
        text: 'Checkout',
        class: 'btn btn-link',
        href: 'checkout.html'
    });

    jQuery("#CheckoutButton").append(link);
});

/**
 * Once this .js is loaded, following scripts will be executed by the browser
 */
// Makes the HTTP GET request and registers on success callback function handleSingleMovieResult
jQuery.ajax({
    dataType: "json", // Setting return data type
    method: "GET", // Setting request method
    url: `home`, // Setting request url, which is mapped by SingleMovieServlet in SingleMovieServlet.java
    success: (resultData) => handleGenreResult(resultData)// Setting callback function to handle data returned successfully by the HomeServlet
});

createTitleResult();
search_form.submit(submitSearchForm);