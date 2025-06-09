let search_form = $("#search_form");

function handleGenreResult(resultData) {
    let genreLinks = $("#genres"); // grab the div where you want to insert links

    resultData.forEach(genre => {
        let glink = `<a href="movie-list.html?genre=${genre['genreId']}&prefix=&query=&title=&year=&director=&star=&page=1&numRows=10&ratingSort=DESC&titleSort=ASC&sortPriority=rating" style="margin-right: 10px;">${genre['genreName']}</a>`;
        genreLinks.append(glink);
    });
}

function createTitleResult(){
    let titleLinks = jQuery("#titles");
    let chars = "ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789*"
    for (let i = 0; i < chars.length; i++){
        let char = chars[i];
        let link = `<a href="movie-list.html?genre=&prefix=${char}&query=&title=&year=&director=&star=&page=1&numRows=10&ratingSort=DESC&titleSort=ASC&sortPriority=rating" style="margin-right: 10px;"> ${char}</a>`;
        titleLinks.append(link);
    }
}

function submitSearchForm(formSubmitEvent) {
    console.log("Submitting search form");
    formSubmitEvent.preventDefault(); // Stop normal form submission

    var queryString = $("#search_form").serialize();
    window.location.href = "movie-list.html?genre=&prefix=&" + queryString + "&page=1&numRows=10&ratingSort=DESC&titleSort=ASC&sortPriority=rating";
}

function handleLookup(query, doneCallback) {
    console.log("autocomplete initiated")

    const stored = sessionStorage.getItem("autocomplete_" + query);
    if (stored) {
        const suggestions = JSON.parse(stored);
        console.log("Using cached result from sessionStorage:", suggestions);
        doneCallback({ suggestions: suggestions });
        return;
    }

    console.log("sending AJAX request to backend Java Servlet")

    // sending the HTTP GET request to the Java Servlet endpoint hero-suggestion
    // with the query data
    jQuery.ajax({
        "method": "GET",
        // generate the request url from the query.
        // escape the query string to avoid errors caused by special characters
        "url": "api/suggestion?query=" + escape(query),
        "success": function(data) {
            // pass the data, query, and doneCallback function into the success handler
            handleLookupAjaxSuccess(data, query, doneCallback)
        },
        "error": function(errorData) {
            console.log("lookup ajax error")
            console.log(errorData)
        }
    })
}

function handleLookupAjaxSuccess(data, query, doneCallback) {


    // parse the string into JSON
    var jsonData = JSON.parse(data);
    console.log("Lookup ajax successful: " + jsonData)

    sessionStorage.setItem("autocomplete_" + query, JSON.stringify(jsonData));

    // call the callback function provided by the autocomplete library
    // add "{suggestions: jsonData}" to satisfy the library response format according to
    //   the "Response Format" section in documentation
    doneCallback( { suggestions: jsonData } );
}

function handleSelectSuggestion(suggestion) {
    if (suggestion["data"]["id"]) {
        window.location.href = "single-movie.html?id=" + suggestion["data"]["id"];
    }

    console.log("you select " + suggestion["value"] + " with ID " + suggestion["data"]["id"])
}

$('#autocomplete').autocomplete({
    lookup: function (query, doneCallback) {
        handleLookup(query, doneCallback)
    },
    onSelect: function(suggestion) {
        handleSelectSuggestion(suggestion)
    },

    deferRequestBy: 300,
    minChars: 3
});

$('#autocomplete').on('input', function() {
    if ($(this).val().trim().length === 0) {
        $(this).autocomplete('hide');
    }
});

function handleNormalSearch(query) {
    console.log("doing normal search with query: " + query);

    let trimmedQuery = query.trim();

    window.location.href = `movie-list.html?genre=&prefix=&query=${trimmedQuery}&title=&year=&director=&star=&page=1&numRows=10&ratingSort=DESC&titleSort=ASC&sortPriority=rating`;
}

// bind pressing enter key to a handler function
$('#autocomplete').keypress(function(event) {
    // keyCode 13 is the enter key
    if (event.keyCode == 13) {
        // pass the value of the input box to the handler function
        handleNormalSearch($('#autocomplete').val())
    }
})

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
    url: `api/home`, // Setting request url, which is mapped by SingleMovieServlet in SingleMovieServlet.java
    success: (resultData) => handleGenreResult(resultData)// Setting callback function to handle data returned successfully by the HomeServlet
});

createTitleResult();
search_form.submit(submitSearchForm);