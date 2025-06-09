let payment_info = $("#payment_info");

function handlePaymentResult(resultData){
    if (resultData['status'] === 'success'){
        window.location.replace('confirmation.html');
    }else{
        alert(resultData['message']);
    }
}

jQuery("#payment_info").submit(function (event) {
        event.preventDefault();
        jQuery.ajax({
            method: "POST",
            url: "api/payment",
            data: payment_info.serialize(),
            success: handlePaymentResult
        })
    }
);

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
        class: 'btn btn-link',
        href: 'checkout.html'
    });

    jQuery("#CheckoutButton").append(link);
});

$.ajax({
    url: 'api/payment',
    type: 'GET',
    dataType: 'json',
    success: function(response) {
        $('#totalCost').html("Total: $" + parseFloat(response.total).toFixed(2));
    }
});