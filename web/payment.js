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