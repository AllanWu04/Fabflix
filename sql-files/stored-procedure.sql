use moviedb;
DROP PROCEDURE IF EXISTS add_movie;
DELIMITER $$
CREATE PROCEDURE add_movie(IN m_title VARCHAR(100), IN m_year INT, IN m_director VARCHAR(100), IN star VARCHAR(100), IN starBirth INT, IN genre VARCHAR(32))
proc: BEGIN
	# This initially checks if the movie already exists (same title, year, director)
	IF (SELECT COUNT(*) FROM movies WHERE title = m_title AND year = m_year AND director = m_director) > 0
    THEN SELECT('ERROR: This movie already exists') AS status;
    LEAVE proc;
    END IF;
    
    # If passed above condition, then we can make the following movie (create m_id and add to movies)
    SET @m_id = CONCAT('tt0', (SELECT MAX(CAST(SUBSTRING(id, -6) AS UNSIGNED) + 1) FROM movies));
    INSERT INTO movies(id, title, year, director) VALUES(@m_id, m_title, m_year, m_director);
    
    # If the star we added does not exist in db add it accordingly
    IF (SELECT COUNT(*) FROM stars WHERE name = star) = 0
    THEN SET @s_id = CONCAT('nm', (SELECT MAX(CAST(SUBSTRING(id, -7) AS UNSIGNED) + 1) FROM movies));
    IF (starBirth is NULL)
    THEN 
    INSERT INTO stars(id, name, birthYear) VALUES(@s_id, star, NULL);
    else
    INSERT INTO stars(id, name, birthYear) VALUES(@s_id, star, starBirth);
    END IF;
    END IF;
    
    # If the genre we added does not exist in db add it accordingly
    IF (SELECT COUNT(*) FROM genres WHERE name = genre) = 0
    THEN SET @g_id = (SELECT MAX(id) FROM genres) + 1;
    INSERT INTO genres(id, name) VALUES(@g_id, genre);
    END IF;
    
    #(We use select rather than above s_id/g_id since these can already exist)
    INSERT INTO genres_in_movies(genreId, movieId) VALUES((SELECT id FROM genres WHERE name = genre LIMIT 1), @m_id);
    INSERT INTO stars_in_movies(starId, movieId) VALUES((SELECT id FROM stars WHERE name = star LIMIT 1), @m_id);
    
    SET @s_id = (SELECT id FROM stars WHERE name = star LIMIT 1);
    SET @g_id = (SELECT id FROM genres WHERE name = genre LIMIT 1);
    SELECT CONCAT('SUCCESS: MovieId - ', @m_id, ', StarId - ', @s_id, ', GenreId - ', @g_id) AS status;
    
END $$
DELIMITER ;