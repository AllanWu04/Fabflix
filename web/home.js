let search_form = $("#search_form");

function handleGenreResult(resultData) {
    let genreLinks = $("#genres"); // grab the div where you want to insert links

    resultData.forEach(genre => {
        let glink = `<a href="movie-list.html?genre=${genre['genreId']}" >${genre['genreName']}</a>`;
        genreLinks.append(glink);
    });
}

function submitSearchForm(formSubmitEvent) {
    console.log("Submitting search form");
    formSubmitEvent.preventDefault(); // Stop normal form submission

    $.ajax({
        url: "movie-list.html",    // send params to movie-list
        method: "POST",
        data: search_form.serialize(), // grabs all fields in the form
        success: function(response) {
            console.log("Successfully submitted search form");
        },
        error: function(xhr, status, error) {
            console.error("Error submitting search form: ", error);
        }
    });
}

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

search_form.submit(submitSearchForm);