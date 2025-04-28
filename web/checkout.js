
function handleCheckout(resultData){
    console.log("handleCheckout: populating cart table from resultData");
    let movieCart = jQuery("#cart");
    movieCart.empty();

    let total = 0;
    for (let i = 0; i < resultData.length; i++){
        let movie = resultData[i];
        let movie_price = movie['price'] * movie['quant'];
        total += movie_price;

        let rowHTML = "";
        rowHTML += "<tr>";

        rowHTML += `<th><a href=single-movie.html?id=${movie['movieId']}>${movie['name']}</a></th>`;
        rowHTML += `<th>
                        <button onclick="updateQuantity('${movie['movieId']}', '${movie['name']}', '${movie['quant']} - 1}')">+</button>
                        ${movie['quant']}
                        <button onclick="updateQuantity('${movie['movieId']}', '${movie['name']}', '${movie['quant'] + 1}')">-</button>
                    </th>`;
        rowHTML += `<th><button onclick="deleteMovie('${movie['movieId']}', '${movie['name']}')">X</button></th>`;
        rowHTML += `<th>$${movie['price']}</th>`
        rowHTML += "<tr>";
        movieCart.append(rowHTML);
    }

    if(resultData.length === 0){
        movieCart.append("<tr><th>N/A</th><th>N/A</th><th>N/A</th><th>N/A</th><th>N/A</th><th>N/A</th></tr>");
    }

    jQuery("#totalCost").text(`Total: $${total.toFixed(2)}`);
}

function updateQuantity(movieId, movieTitle, quant){
    jQuery.ajax({
        method: "POST",
        url: "checkout",
        data: {
            modify: "update",
            movieId: movieId,
            quant: quant,
        },
        success: function(resultData){
            console.log(resultData)
            if(quant > 0) {let successMessage = "\"" + movieTitle + "\" added to cart.";
                displayMessage(successMessage, "success");
            }

            else if(quant < 0){
                let successMessage = "\"" + movieTitle + "\" removed from cart.";
                displayMessage(successMessage, "success");
            }

            handleCheckout(resultData.items);
        },
        error: function(){
            if(quant >0) {
                let errorMessage = "Failed to add \"" + movieTitle + "\" to cart.";
                displayMessage(errorMessage, "error");
            }
            else if(quant < 0){
                let errorMessage = "Failed to remove \"" + movieTitle + "\" from cart.";
                displayMessage(errorMessage, "error");
            }
        }
    })
}

function deleteMovie(movieId, movieTitle){
    jQuery.ajax({
        method: "POST",
        url: "checkout",
        data: {
            modify: "delete",
            movieId: movieId,
            quant: 0
        },
        success: function(resultData){
            let successMessage = "\"" + movieTitle + "\" fully removed from cart.";
            displayMessage(successMessage, "success");
            handleCheckout(resultData.itmes);
        },
        error: function(){
            let errorMessage = "Failed to fully remove \"" + movieTitle + "\" from cart.";
            displayMessage(errorMessage, "error");
        }
    })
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
    url: "checkout",
    success: (resultData) => handleCheckout(resultData.items) // Setting callback function to handle data returned successfully by the MovieListServlet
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

// Back to movie list hyperlink
jQuery(document).ready(function() {
    $.ajax({
        url: 'param',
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