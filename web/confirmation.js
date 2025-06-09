function handleConfirmation(resultData){
    console.log("handleConfirmation: populate order table");
    let movieCart = jQuery("#cart");

    let total = 0;
    for (let i = 0; i < resultData.length; i++){
        let movie = resultData[i];
        let movie_price = movie['price'] * movie['quantity'];

        total += movie_price;

        let rowHTML = "";
        rowHTML += "<tr>";
        rowHTML += `<th>${movie['saleId']}</th>`;
        rowHTML += `<th><a href=single-movie.html?id=${movie['movieId']}>${movie['movieTitle']}</a></th>`;
        rowHTML += `<th>${movie['quantity']}</th>`;
        rowHTML += `<th>$${(movie['price'] * movie['quantity']).toFixed(2)}</th>`;
        rowHTML += "<tr>";

        movieCart.append(rowHTML);
    }
    movieCart.append(`<tr><th></th><th></th><th></th><th>$${total.toFixed(2)}</th></tr>`);
}

jQuery.ajax({
    dataType: "json",
    method: "GET",
    url: "api/confirmation",
    success: (resultData) => handleConfirmation(resultData)
});

jQuery(document).ready(function () {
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

// Back to home hyperlink
jQuery(document).ready(function() {
    let link = jQuery('<a>', {
        text: 'Checkout',
        class: 'btn btn-link',
        href: 'checkout.html'
    });

    jQuery("#CheckoutButton").append(link);
});