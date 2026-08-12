#pragma once
#define TRIP_NAME_LEN 30
#define TRIP_TIME_LEN 20
#define TRIP_HEADER "id,name,initial_x,initial_y,final_x,final_y,timestamp,motive"
#define MOTIVE_NAME { \
    "OTHER", "EDUCATION", "EMPLOYMENT", "SERVICE", "COMMERCE", \
    "CULTURAL", "LEISURE", "RESIDENTIAL", "TRANSURBAN" \
}

struct location_s {
    double x;
    double y;
};

typedef struct location_s location_t;

enum motive_e {
    OTHER,
    EDUCATION,
    EMPLOYMENT,
    SERVICE,
    COMMERCE,
    CULTURAL,
    LEISURE,
    RESIDENTIAL,
    TRANSURBAN,
    MOTIVE_COUNT
};

typedef enum motive_e motive_t;

struct trip_s {
    int id;
    char name[TRIP_NAME_LEN];
    location_t initial;
    location_t final;
    char timestamp[TRIP_TIME_LEN];
    motive_t motive;
};

typedef struct trip_s trip_t;
