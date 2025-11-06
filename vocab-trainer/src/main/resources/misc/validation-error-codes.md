# Validation Error Codes

This document lists all validation error codes used in the API.

## Chapter Errors (100-199)

| Code | Field      | Description                                              |
|------|------------|----------------------------------------------------------|
| 101  | title      | Chapter title is required and must not be blank          |
| 102  | orderIndex | Chapter order index is required                          |
| 103  | deckId     | Deck ID is required                                      |
| 104  | title      | Chapter title is required and must not be blank (update) |
| 105  | orderIndex | Chapter order index is required (update)                 |

## Deck Errors (200-299)

| Code | Field    | Description                                              |
|------|----------|----------------------------------------------------------|
| 201  | title    | Deck title is required and must not be blank             |
| 202  | language | Deck language is required and must not be blank          |
| 203  | title    | Deck title is required and must not be blank (update)    |
| 204  | language | Deck language is required and must not be blank (update) |

## Chapter-Word Association Errors (700-799)

| Code | Field     | Description            |
|------|-----------|------------------------|
| 701  | chapterId | Chapter ID is required |
| 702  | wordId    | Word ID is required    |

## Deck User Permission Errors (800-899)

| Code | Field  | Description         |
|------|--------|---------------------|
| 801  | deckId | Deck ID is required |
| 802  | userId | User ID is required |
| 803  | role   | Role is required    |
| 804  | email  | Email is required   |
| 805  | email  | Email must be valid |

## Word Errors (1000-1999)

| Code | Field        | Description                                                  |
|------|--------------|--------------------------------------------------------------|
| 1001 | baseForm     | Word base form is required and must not be blank             |
| 1002 | translations | Translations list is required and must not be empty          |
| 1003 | deckId       | Deck ID is required                                          |
| 1004 | baseForm     | Word base form is required and must not be blank (update)    |
| 1005 | translations | Translations list is required and must not be empty (update) |

## Error Response Format

When validation errors occur, the API returns a 400 Bad Request with the following format:

```json
{
  "validationErrors": [
    "1001",
    "1002"
  ]
}
```

Multiple validation errors can be returned at once.
