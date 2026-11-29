#pragma once

#include "math.h"
#define PI 3.14159265358979323846

struct vector_s {
    double x;
    double y;
};

typedef struct vector_s vector_t;

#define VECTOR_NAN (vector_t) { NAN, NAN }
#define VECTOR_INFINITY (vector_t) { INFINITY, INFINITY }

struct segment_s {
    vector_t first;
    vector_t second;
};

typedef struct segment_s segment_t;

struct polygon_s {
    int size;
    vector_t *corners;
};

typedef struct polygon_s polygon_t;

char **read_file_list(char *filename, int *count);
double ranged_random(int min, int max, int dec);

double vector_dot_product(vector_t a, vector_t b);

vector_t segment_intersection(segment_t a, segment_t b);

polygon_t *create_polygon(int count, ...);
void destroy_polygon(polygon_t *polygon);
double polygon_area(polygon_t *poly);
int polygon_dominant_axis(polygon_t *polygon);
vector_t polygon_find_bounds(int vertices_len, vector_t *vertices, vector_t normalized);
//polygon_t *polygon_split_line(polygon_t *polygon, segment_t line);
//polygon_t **polygon_obb_splitting(polygon_t *initial, double max_area, int *returning_size);