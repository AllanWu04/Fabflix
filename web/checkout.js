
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
        // get column data
        rowHTML += `<th><a href=single-movie.html?id=${movie['movieId']}>${movie['name']}</a></th>`;
        rowHTML += `<th>
                        <button onclick="updateQuantity('${movie['movieId']}', ${movie['quant'] - 1})">-</button>
                        ${movie['quant']}
                        <button onclick="updateQuantity('${movie['movieId']}', ${movie['quant'] + 1})">+</button>
                    </th>`;
        rowHTML += `<th><button onclick="deleteMovie('${movie['movieId']}')">X</button></th>`;
        rowHTML += `<th>$${movie['price']}</th>`
        rowHTML += "<tr>";
        movieCart.append(rowHTML);
    }
    jQuery("#totalCost").text(`Total: $${total}`);
}

function updateQuantity(movieId, quant){
    jQuery.ajax({
        method: "POST",
        url: "api/checkout",
        data: {
            modify: "update",
            movieId: movieId,
            quant: quant,
        },
        success: function (resultData){
            handleCheckout(resultData);
        }
    })
}

function deleteMovie(movieId){
    jQuery.ajax({
        method: "POST",
        url: "api/checkout",
        data: {
            modify: "delete",
            movieId: movieId,
            quant: 0
        },
        success: function(resultData){
            handleCheckout(resultData);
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
    url: "api/checkout", // Setting request url, which is mapped by MovieListServlet in MovieListServlet.java
    success: (resultData) => handleCheckout(resultData) // Setting callback function to handle data returned successfully by the MovieListServlet
});