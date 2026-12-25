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


# region Kanji lists
# region Most frequent
def test_looking_up_the_first_most_frequently_used_kanji(client):
    # Given: The dictionary service is running with standard data

    # When: The user looks up the first 5 most frequently used kanji
    response = client.get("/api/v1/kanji/lists/most-frequent", params={"limit": 5})

    # Then: 5 kanji are returned
    # And: Those with a lower frequency ranking come first
    # And: The user gets information on follow-up data.
    assert response.status_code == 200
    page = response.json()
    assert page["pagination"] == {
        "currentOffset": 0, "limit": 5, "nextOffset": 5, "totalRecords": 18,
    }
    assert [(kanji["literal"], kanji["context"]) for kanji in page["kanji"]] == [
        ("日", "# 1"),
        ("五", "# 31"),
        ("気", "# 113"),
        ("海", "# 200"),
        ("引", "# 218"),
    ]


def test_looking_up_the_last_most_frequently_used_kanji(client):
    # Given: The dictionary service is running with standard data

    # When: The user looks up the last 4 most frequently used kanji.
    response = client.get(
        "/api/v1/kanji/lists/most-frequent",
        params={"limit": 4, "offset": 14},
    )

    # Then: 4 kanji are returned
    # And: Those with a lower frequency ranking come first.
    # And: The user gets information that there are no further kanji.
    assert response.status_code == 200
    page = response.json()
    assert page["pagination"] == {
        "currentOffset": 14, "limit": 4, "nextOffset": 18, "totalRecords": 18,
    }
    assert [(kanji["literal"], kanji["context"]) for kanji in page["kanji"]] == [
        ("伍", "# 1881"),
        ("郁", "# 1920"),
        ("汽", "# 2020"),
        ("饗", "# 2347"),
    ]


def test_looking_up_all_most_frequently_used_kanji(client):
    # Given: The dictionary service is running with standard data

    # When: The user looks up all most frequently used kanji in three
    # batches
    first_response = client.get("/api/v1/kanji/lists/most-frequent", params={"limit": 7})
    assert first_response.status_code == 200
    first_page = first_response.json()

    second_response = client.get(
        "/api/v1/kanji/lists/most-frequent",
        params={"limit": 7, "offset": first_page["pagination"]["nextOffset"]},
    )
    assert second_response.status_code == 200
    second_page = second_response.json()

    third_response = client.get(
        "/api/v1/kanji/lists/most-frequent",
        params={"limit": 7, "offset": second_page["pagination"]["nextOffset"]},
    )

    # Then: 7 kanji are returned for the first and second batch
    # And: The last batch contains the remaining 4 kanji and a signal that
    # there are no more kanji.
    assert third_response.status_code == 200
    third_page = third_response.json()

    assert first_page["pagination"] == {
        "currentOffset": 0, "limit": 7, "nextOffset": 7, "totalRecords": 18,
    }
    assert second_page["pagination"] == {
        "currentOffset": 7, "limit": 7, "nextOffset": 14, "totalRecords": 18,
    }
    assert third_page["pagination"] == {
        "currentOffset": 14, "limit": 7, "nextOffset": 21, "totalRecords": 18,
    }

    assert [(kanji["literal"], kanji["context"]) for kanji in first_page["kanji"]] == [
        ("日", "# 1"),
        ("五", "# 31"),
        ("気", "# 113"),
        ("海", "# 200"),
        ("引", "# 218"),
        ("語", "# 301"),
        ("美", "# 462"),
    ]
    assert [(kanji["literal"], kanji["context"]) for kanji in second_page["kanji"]] == [
        ("響", "# 502"),
        ("異", "# 631"),
        ("郡", "# 965"),
        ("郷", "# 1077"),
        ("悟", "# 1411"),
        ("郭", "# 1670"),
        ("吾", "# 1828"),
    ]
    assert [(kanji["literal"], kanji["context"]) for kanji in third_page["kanji"]] == [
        ("伍", "# 1881"),
        ("郁", "# 1920"),
        ("汽", "# 2020"),
        ("饗", "# 2347"),
    ]


def test_looking_up_the_most_frequently_used_kanji_without_specifying_an_amount(client):
    # Given: The dictionary service is running with standard data

    # When: The user looks up the most frequent kanji.
    # And: They do not specify the amount of kanji they want to get
    response = client.get("/api/v1/kanji/lists/most-frequent")

    # Then: The information that this request cannot be satisfied is returned.
    assert response.status_code == 400
    assert response.content == b""
# endregion
# endregion
