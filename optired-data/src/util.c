#include "util.h"

#include "stdlib.h"
#include "stdio.h"
#include "string.h"
#include "stdarg.h"

double ranged_random(int min, int max, int dec) {
    double mult = pow(10, dec);
    int mult_i = mult;
    int random = (rand() % (max * mult_i - min * mult_i + 1)) + min * mult_i;

    return random / mult;
}

char **read_file_list(char *filename, int *count) {
    FILE *file = fopen(filename, "r");

    if (file == NULL)
        return NULL;

    fseek(file, 0, SEEK_END);
    int size = ftell(file);
    fseek(file, 0, SEEK_SET);

    char *content = malloc(sizeof(char) * (size + 1));

    if (content == NULL) {
        fclose(file);
        return NULL;
    }

    content[fread(content, sizeof(char), size, file)] = '\0';
    fclose(file);

    *count = 1;

    for (int i = 0; i < size; i++)
        if (content[i] == '\n')
            (*count)++;
    
    char **list = malloc(sizeof(char *) * (*count));

    if (list == NULL) {
        free(content);
        return NULL;
    }

    char *ptr = content;

    for (int i = 0; i < *count; i++) {
        list[i] = ptr;
        
        char *newline = strchr(ptr, '\n');
        if (newline != NULL) {
            *newline = '\0';
            ptr = newline + 1;
        }
    }

    return list;
}

double vector_dot_product(vector_t a, vector_t b) {
    return a.x * b.x + a.y * b.y;
}

vector_t segment_intersection(segment_t a, segment_t b) {
    vector_t vector;

    double am = sqrt(pow(a.first.x - a.second.x, 2) + pow(a.first.y - a.second.y, 2));
    double an = a.first.y - (am * a.first.x);

    double bm = sqrt(pow(b.first.x - b.second.x, 2) + pow(b.first.y - b.second.y, 2));
    double bn = b.first.y - (bm * b.first.x);

    if (am == bm) {
        if (an == bn)
            return VECTOR_INFINITY;

        return VECTOR_NAN;
    }

    vector.x = (bn - an) / (am - bm);
    vector.y = am * vector.x + an;

    return vector;
}

polygon_t *create_polygon(int count, ...) {
    va_list args;
    va_start(args, count);

    polygon_t *polygon = malloc(sizeof(polygon_t));
    polygon->size = count;
    polygon->corners = malloc(sizeof(vector_t) * count);

    for (int i = 0; i < count; i++) {
        vector_t *loc = va_arg(args, vector_t *);

        polygon->corners[i].x = loc->x;
        polygon->corners[i].y = loc->y;
    }
    
    va_end(args);

    return polygon;
}

void destroy_polygon(polygon_t *polygon) {
    free(polygon->corners);
    free(polygon);
}

double polygon_area(polygon_t *poly) {
    double sum_x = 0;
    double sum_y = 0;

    for (int i = 0; i < poly->size; i++) {
        vector_t current = poly->corners[i];
        vector_t next = poly->corners[(i + 1) % poly->size];

        sum_x += current.x * next.y;
        sum_y += current.y * next.x;
    }

    return fabs(sum_x - sum_y) / 2;
}

int polygon_dominant_axis(polygon_t *polygon) {
    double lengths[360] = {0};
    
    for (int i = 0; i < polygon->size; i++) {
        vector_t first = polygon->corners[i];
        vector_t second = polygon->corners[(i + 1) % polygon->size];
        
        double diff_x = second.x - first.x;
        double diff_y = second.y - first.y;
        double len = sqrt(pow(diff_x, 2) + pow(diff_y, 2));
        
        if (len == 0)
            continue;
        
        double angle_rad = atan2(diff_y, diff_x);
        double angle_deg = angle_rad * (180 / PI);
        int angle_norm = ((int) angle_deg + 360) % 180;
        int angle = angle_norm % 180;

        lengths[angle] += len;
    }
    
    int angle_dom = 0;
    int max_len = 0;

    for (int i = 0; i < 360; i++) {
        int len = lengths[i];

        if (len > max_len) {
            max_len = len;
            angle_dom = i;
        }
    }
    
    return angle_dom;
}

vector_t polygon_find_bounds(int vertices_len, vector_t *vertices, vector_t normalized) {
    double min_bound = INFINITY;
    double max_bound = -INFINITY;

    for (int i = 0; i < vertices_len; i++) {
        vector_t vertex = vertices[i];
        double projection = vector_dot_product(vertex, normalized);

        if (projection < min_bound)
            min_bound = projection;
        
        if (projection > max_bound)
            max_bound = projection;
    }
        
    vector_t bounds = { min_bound, max_bound };

    return bounds;
}

/* TODO: Finish this damn function.
polygon_t *polygon_split_line(polygon_t *polygon, segment_t line) {
    intersections = [] ??
    int extended_vertices_size = polygon->size;
    int extended_vertices_used = 0;
    vector_t *extended_vertices = malloc(sizeof(vector_t) * extended_vertices_size);

    for (int i = 0; i < polygon->size; i++) {
        vector_t current_vertex = polygon->corners[i];
        vector_t next_vertex = polygon->corners[(i + 1) % polygon->size];

        if (extended_vertices_used + 1 >= extended_vertices_size)
            extended_vertices = realloc(extended_vertices, sizeof(vector_t * (++extended_vertices_size));
        
        extended_vertices[extended_vertices_used++] = current_vertex;

        vector_t intersect = segment_intersection();

        if ()
    }
}

--- PSEUDOCODE

FUNCTION cut_polygon_by_line(polygon_vertices, cutting_line):
    intersections = []
    extended_vertices = []
    
    // Step 1: Find intersections and build extended vertex list
    FOR i FROM 0 TO length(polygon_vertices) - 1:
        current_vertex = polygon_vertices[i]
        next_vertex = polygon_vertices[(i + 1) % length(polygon_vertices)]
        
        APPEND current_vertex TO extended_vertices
        
        IF line_intersects_segment(cutting_line, current_vertex, next_vertex):
            pt = get_intersection_point(cutting_line, current_vertex, next_vertex)
            APPEND pt TO intersections
            APPEND pt TO extended_vertices
            
    // If the line doesn't cross at least two edges, no cut happens
    IF length(intersections) < 2:
        RETURN [polygon_vertices] 
        
    // Step 2: Sort intersections along the cutting line to handle pairs
    sort_points_along_line(intersections, cutting_line)
    
    polygon_A = []
    polygon_B = []
    
    // Step 3: Classify and separate vertices
    FOR EACH vertex IN extended_vertices:
        side = get_side_of_line(cutting_line, vertex)
        
        IF side == LEFT OR vertex IN intersections:
            APPEND vertex TO polygon_A
        IF side == RIGHT OR vertex IN intersections:
            APPEND vertex TO polygon_B
            
    // Step 4: Clean up duplicate sequential vertices
    polygon_A = remove_duplicates(polygon_A)
    polygon_B = remove_duplicates(polygon_B)
    
    RETURN [polygon_A, polygon_B]
*/

/* TODO: Finish this damn function.
polygon *polygon_split_angle(polygon_t *polygon, double angle, double ratio) {
    double total_area = polygon_area(polygon);
    double target_area = total_area * ratio;
    double theta = angle * PI / 180.0;

    vector_t direction = { cos(theta), sin(theta) };
    vector_t normalized = { -sin(theta), cos(theta) };
    vector_t projection = polygon_find_bounds(polygon, normalized);

    double low = projection.x;
    double high = projection.y;
    double best_offset = low;
    best_sub_polygon = null !!!!

    for (int i = 0; i <= 30; i++) {
        double mid = (low + high) / 2;
        line_t line = ;
        line = CreateLineFromProjection(mid, direction, normalized)

        polygon_t *aproximation = polygon_split_line();
    }
    --- PSEUDOCODE
    // 3. Binary search along the normal axis to find the exact split line position
    low = min_proj
    high = max_proj
    best_offset = low
    best_sub_polygon = null
    
    For iter = 0 to 30:  // Binary search iterations for precision
        mid = (low + high) / 2.0
        line = CreateLineFromProjection(mid, dir_v, norm_v)
        
        // Clip/Split polygon by this infinite line
        part_A, part_B = CutPolygonByLine(polygon, line)
        area_A = CalculateArea(part_A)
        
        If area_A < target_area then
            low = mid
        Else
            high = mid
        End If
        
        best_offset = mid
        best_sub_polygon = part_A
    End For
    
    Return ClipPolygonByLine(polygon, CreateLineFromProjection(best_offset, dir_v, norm_v))
End Function
*/

/*
polygon_t **polygon_obb_splitting(polygon_t *initial, double max_area, int *returning_size) {
    int queue_size = polygon_area(initial) / max_area;
    int queue_used = 1;
    polygon_t **queue = malloc(sizeof(polygon_t *) * queue_size);
    queue[0] = initial;

    int result_size = queue_size;
    int result_used = 0;
    polygon_t **result = malloc(sizeof(polygon_t *) * result_size);

    while (queue_used != 0) {
        polygon_t *current = queue[0];

        for (int i = 0; i < queue_used - 1; i++)
            queue[i] = queue[i + 1];
        
        queue[--queue_used] = NULL;

        double current_area = polygon_area(current);

        if (current_area <= max_area) {
            if (result_used >= result_size)
                result = realloc(result, sizeof(polygon_t *) * (++result_size));

            result[result_used++] = current;
            continue;
        }
        
        double cut_angle = (polygon_dominant_axis(current) + ranged_random(-5, 5, 0)) % 360;
        double split_ratio = 0.5 + ranged_random(-10, 10, -2);
        
        
        // TODO: Next 3 lines are pseudocode, need this implemented.
        poly_left, poly_right = split_polygon(current_poly, cut_angle, split_ratio)
            
        queue.append(poly_left)
        queue.append(poly_right)
    }

    *returning_size = result_used;

    return result;
}
*/