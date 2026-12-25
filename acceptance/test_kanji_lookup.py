# region Looking up individual kanji
def test_looking_up_a_valid_kanji_by_literal(client):
    # Given: The dictionary service is running with standard data

    # When: The user searches for "海"
    response = client.get("/api/v1/kanji/海")

    # Then: The information on the kanji "海" is returned
    assert response.status_code == 200
    assert response.json() == {
        "literal": "海",
        "strokeCount": 9,
        "taughtInGrade": 2,
        "groups": [
            {
                "meanings": [
                    {"meaning": "sea", "iso639LanguageCode": "en"},
                    {"meaning": "ocean", "iso639LanguageCode": "en"},
                ],
                "onyomi": ["カイ"],
                "kunyomi": ["うみ"],
            },
        ],
        "nanori": [
            "あ", "あま", "うな", "うん", "え", "か", "た", "ひろ", "ひろし", "ぶ", "まち",
            "まま", "み", "め", "わたる",
        ],
    }


def test_looking_up_a_kanji_in_another_language_by_literal(client):
    # Given: The dictionary service is running with standard data

    # When: The user searches for "海"
    # And: They prefer results in Portuguese
    # And: There are meanings for this kanji in Portuguese
    response = client.get(
        "/api/v1/kanji/海",
        headers={"Accept-Language": "pt-PT,pt;q=0.9,es;q=0.8,en;q=0.7"},
    )

    # Then: The information on the kanji "海" is returned
    # And: Only the Portuguese meanings are presented to the user
    assert response.status_code == 200
    assert response.json() == {
        "literal": "海",
        "strokeCount": 9,
        "taughtInGrade": 2,
        "groups": [
            {
                "meanings": [
                    {"meaning": "oceano", "iso639LanguageCode": "pt"},
                    {"meaning": "mar", "iso639LanguageCode": "pt"},
                ],
                "onyomi": ["カイ"],
                "kunyomi": ["うみ"],
            },
        ],
        "nanori": [
            "あ", "あま", "うな", "うん", "え", "か", "た", "ひろ", "ひろし", "ぶ", "まち",
            "まま", "み", "め", "わたる",
        ],
    }


def test_looking_up_a_kanji_without_meanings_in_the_requested_language(client):
    # Given: The dictionary service is running with standard data

    # When: The user searches for "美"
    # And: They prefer results in Dutch
    # And: There are no meanings for this kanji in Dutch
    response = client.get(
        "/api/v1/kanji/美",
        headers={"Accept-Language": "nl-NL,nl;q=0.9,de;q=0.8,en;q=0.7"},
    )

    # Then: The information on the kanji "美" is returned
    # And: The meanings are returned in the global fallback language,
    # i.e. English
    assert response.status_code == 200
    assert response.json() == {
        "literal": "美",
        "strokeCount": 9,
        "taughtInGrade": 3,
        "groups": [
            {
                "meanings": [
                    {"meaning": "beauty", "iso639LanguageCode": "en"},
                    {"meaning": "beautiful", "iso639LanguageCode": "en"},
                ],
                "onyomi": ["ビ", "ミ"],
                "kunyomi": ["うつく.しい"],
            },
        ],
        "nanori": ["はる", "よし", "よしみ", "り"],
    }


def test_looking_up_an_invalid_kanji_by_literal(client):
    # Given: The dictionary service is running with standard data

    # When: The user searches for "umi"
    response = client.get("/api/v1/kanji/umi")

    # Then: The information that such a kanji does not exist is returned
    assert response.status_code == 404
    assert response.content == b""
# endregion
