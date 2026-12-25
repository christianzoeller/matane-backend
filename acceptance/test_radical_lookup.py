def test_looking_up_a_valid_radical_by_literal(client):
    response = client.get("/api/v1/radical/五")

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
