
function handleStarListResult(resultData) {
    console.log("handleStarListData: populating star_list table from resultData");

    // Populate the star_list table
    // Find the empty table body by id "movie_list_table_body"
    let star_listTableBodyElement = jQuery("#star_list_table_body");

    // Iterate through resultData, no more than 20 entries
    for (let i = 0; i < resultData.length; i++) {
        // Concatenate the html tags with resultData jsonObject
        let rowHTML = "";
        rowHTML += "<tr>";

        // get column data
        rowHTML += `<th><a href="/movie-list/star?id=${resultData[i]['starId']}">${resultData[i]['movieTitle']}</a></th>`;
        rowHTML += `<th>${resultData[i]['movieYear']}</th>`;
        rowHTML += `<th>${resultData[i]['movieDirector']}</th>`;

        // get all stars
        if(resultData[i]['movieStars'] == null) {
            rowHTML += "<th>N/A</th>";
        }

        else {
            // split the string into an array of "id:name" pairs
            let starsArray = resultData[i]['movieStars'].split(',');

            // for each star split into id and name and create hyperlink
            let starLinks = starsArray.map(star => {
                let [starId, starName] = star.trim().split(':'); // split each "id:name" pair
                return `<a href="/movie-list/star?id=${starId}">${starName}</a>`;
            });

            // Join the starLinks with ", " separator and insert it into the table cell
            let starLinksString = starLinks.join(', ');
            rowHTML += `<th>${starLinksString}</th>`;
        }

        // get rating
        if (resultData[i]['movieRating'] == null) {
            rowHTML += "<th>N/A</th>";
        }

        else {
            rowHTML += `<th>${resultData[i]['movieRating']}</th>`;
        }

        rowHTML += "</tr>";

        // Append the row created to the table body, which will refresh the page
        movie_listTableBodyElement.append(rowHTML);
    }
}

jQuery.ajax({
    dataType: "json", // Setting return data type
    method: "GET", // Setting request method
    url: "single-star-list", // Setting request url, which is mapped by MovieListServlet in MovieListServlet.java
    success: (resultData) => handleStarListResult(resultData) // Setting callback function to handle data returned successfully by the StarsServlet
});