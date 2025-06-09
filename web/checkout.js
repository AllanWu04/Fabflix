
function handleCheckout(resultData){
    console.log("handleCheckout: populating cart table from resultData");
    let movieCart = jQuery("#cart");
    movieCart.empty();

    let total = 0;
    for (let i = 0; i < resultData.length; i++){
        let movie = resultData[i];
        let movie_price = movie['price'] * movie['quantity'];

        total += movie_price;

        let rowHTML = "";
        rowHTML += "<tr>";

        rowHTML += `<th><a href=single-movie.html?id=${movie['movieId']}>${movie['movieTitle']}</a></th>`;
        rowHTML += `<th>$${movie['price'].toFixed(2)}</th>`;
        rowHTML += `<th>${movie['quantity']}</th>`;
        rowHTML += `<th>
                        <button onclick="addMovie('${movie['movieId']}', '${movie['movieTitle']}')">+</button>
                        <button onclick="removeMovie('${movie['movieId']}', '${movie['movieTitle']}')">-</button>
                        <button onclick="deleteMovie('${movie['movieId']}', '${movie['movieTitle']}')">X</button>
                    </th>`;
        rowHTML += `<th>$${(movie['price'] * movie['quantity']).toFixed(2)}</th>`;
        rowHTML += "<tr>";

        movieCart.append(rowHTML);
    }

    movieCart.append(`<tr><th></th><th></th><th></th><th></th><th>$${total.toFixed(2)}</th></tr>`);
}

function addMovie(movieId, movieTitle) {
    $.ajax({
        type: "POST",
        url: "api/checkout",
        data: {
            movieId: movieId,
            action: "add"
        },
        success: function() {
            jQuery.ajax({
                method: "GET",
                url: "api/checkout",
                success: function(resultData){
                    handleCheckout(resultData);
                }
            })

            let successMessage = "Successfully added \"" + movieTitle + "\" to cart.";
            displayMessage(successMessage, "success");
        },
        error: function() {
            let errorMessage = "Failed to add \"" + movieTitle + "\" to cart.";
            displayMessage(errorMessage, "error");
        }
    });
}

function removeMovie(movieId, movieTitle) {
    $.ajax({
        type: "POST",
        url: "api/checkout",
        data: {
            movieId: movieId,
            action: "remove"
        },
        success: function() {
            jQuery.ajax({
                method: "GET",
                url: "api/checkout",
                success: function(resultData){
                    handleCheckout(resultData);
                }
            })

            let successMessage = "Successfully removed \"" + movieTitle + "\" from cart.";
            displayMessage(successMessage, "success");
        },
        error: function() {
            let errorMessage = "Failed to remove \"" + movieTitle + "\" from cart.";
            displayMessage(errorMessage, "error");
        }
    });
}

function deleteMovie(movieId, movieTitle){
    $.ajax({
        type: "POST",
        url: "api/checkout",
        data: {
            movieId: movieId,
            action: "delete"
        },
        success: function() {
            jQuery.ajax({
                method: "GET",
                url: "api/checkout",
                success: function(resultData){
                    handleCheckout(resultData);
                }
            })

            let successMessage = "Successfully removed all \"" + movieTitle + "\"'s from cart.";
            displayMessage(successMessage, "success");
        },
        error: function() {
            let errorMessage = "Failed to remove all \"" + movieTitle + "\"'s from cart.";
            displayMessage(errorMessage, "error");
        }
    });
}

jQuery(document).on("click", "#purchase", function(event){
    console.log("Go to payment page");
    event.preventDefault();
    window.location.replace("payment.html");
    }
);

jQuery.ajax({
    dataType: "json", // Setting return data type
    method: "GET", // Setting request method
    url: "api/checkout",
    success: (resultData) => handleCheckout(resultData) // Setting callback function to handle data returned successfully by the MovieListServlet
});

// Back to home hyperlink
jQuery(document).ready(function() {
    let link = jQuery('<a>', {
        text: 'Home',
        class: 'btn btn-link',
        href: 'home.html'
    });

    jQuery("#HomeButton").append(link);
});

// Back to home hyperlink
jQuery(document).ready(function() {
    let link = jQuery('<a>', {
        text: 'Checkout',
        class: 'btn btn-link',
        href: 'checkout.html'
    });

    jQuery("#CheckoutButton").append(link);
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