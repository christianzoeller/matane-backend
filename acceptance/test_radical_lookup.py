# region Looking up individual radicals
def test_looking_up_a_valid_radical_by_literal(client):
    # Given: The dictionary service is running with standard data

    # When: The user searches for "五"
    response = client.get("/api/v1/radical/五")

    # Then: The information on the radical "五" is returned
    assert response.status_code == 200
    assert response.json() == {
        "literal": "五",
        "strokeCount": 4,
        "numberOfKanji": 14,
        "kanjiWithStrokeCounts": {
            "五": 4,
            "伍": 6,
            "吾": 7,
            "悟": 10,
            "梧": 11,
            "語": 14,
            "唔": 10,
            "圄": 10,
            "寤": 14,
            "晤": 11,
            "牾": 11,
            "珸": 11,
            "衙": 13,
            "齬": 22,
        },
    }


def test_looking_up_an_invalid_radical_by_literal(client):
    # Given: The dictionary service is running with standard data

    # When: The user searches for "悟"
    response = client.get("/api/v1/radical/悟")

    # Then: The information that such a radical does not exist is returned
    assert response.status_code == 404
    assert response.content == b""
# endregion
