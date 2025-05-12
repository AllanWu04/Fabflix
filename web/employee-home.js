
function handleMetaData(resultData){
    let metadata = $("#metadata-tables");
    metadata.empty();
    for (let i = 0; i < resultData.length; i++){
        let tableName = resultData[i]["table"];
        let columns = resultData[i]["columns"];
        //Table heading
        let tableHtml = `
            <div class="container mb-4">
                <table class="table table-striped table-bordered table-dark">
                    <thead>
                        <tr>
                            <th colspan="2" style="color:#000000; background-color: #8094ac; font-size: 20px;">
                                <strong>${tableName}</strong>
                            </th>
                        </tr>
                        <tr>
                            <td style="color:#000000; background-color: #8094ac;">Attribute</td>
                            <td style="color:#000000; background-color: #8094ac;">Type</td>
                        </tr>
                    </thead>
                    <tbody>`;

        for (let j = 0; j < columns.length; j++) {
            if (j % 2 === 1) {//Odd rows
                tableHtml += `
                    <tr style="color:#000000; background-color: #8fb2d1;">
                        <td>${columns[j]["name"]}</td>
                        <td>${columns[j]["type"]}</td>
                    </tr>`;
            }else{//Even rows
                tableHtml += `
                    <tr style="color:#000000; background-color: #9aacc3;">
                        <td>${columns[j]["name"]}</td>
                        <td>${columns[j]["type"]}</td>
                    </tr>`;
            }
        }

        tableHtml += `
                    </tbody>
                </table>
            </div>`;

        metadata.append(tableHtml);
    }
}

jQuery(document).ready(function() {
    let link = jQuery('<a>', {
        text: 'AddMovieStar',
        class: 'btn btn-link',
        href: 'employee-add-star.html'
    });
    jQuery("#AddStarButton").append(link);
});

jQuery(document).ready(function() {
    let link = jQuery('<a>', {
        text: 'AddMovie',
        class: 'btn btn-link',
        href: 'employee-add-movie.html'
    });
    jQuery("#AddMovieButton").append(link);
});

jQuery(document).ready(function() {
    let link = jQuery('<a>', {
        text: 'MovieHome',
        class: 'btn btn-link',
        href: 'home.html'
    });
    jQuery("#MovieHomeButton").append(link);
});

jQuery.ajax({
    method: "GET",
    url: "api/metadata",
    success: handleMetaData
});