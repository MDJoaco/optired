#pragma once

struct location_s {
    double x;
    double y;
};

typedef struct location_s location_t;

/*
class Block:
    def __init__(self, polygon_geometry):
        self.geometry = polygon_geometry # Coordinates of corners
        self.zone_type = "UNASSIGNED"
        self.parcels = []

function generate_city_blocks(initial_polygon, max_block_area):
    queue = [initial_polygon]
    final_blocks = []

    while queue is not empty:
        current_poly = queue.pop(0)

        if calculate_area(current_poly) <= max_block_area:
            final_blocks.append(Block(current_poly))
        else:
            # 1. Choose cutting axis (alternate horizontal/vertical with slight random tilt)
            cut_angle = get_dominant_axis(current_poly) + random_range(-5, 5) # in degrees
            
            # 2. Add an offset so it doesn't split perfectly in half
            split_ratio = 0.5 + random_range(-0.1, 0.1) # 40% to 60% split
            
            # 3. Slice the polygon into two pieces
            poly_left, poly_right = split_polygon(current_poly, cut_angle, split_ratio)
            
            # Save both pieces back to process further if they are still too big
            queue.append(poly_left)
            queue.append(poly_right)

    return final_blocks
*/

struct polygon_s {
    int size;
    location_t *corners;
};

typedef struct polygon_s polygon_t;

char **read_file_list(char *filename, int *count);
double ranged_random(int min, int max, int dec);