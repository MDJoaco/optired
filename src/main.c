#include "main.h"

#include "stdlib.h"
#include "string.h"
#include "stdio.h"
#include "time.h"
#include "util.h"
#include <stdio.h>

const char *motive_name[] = MOTIVE_NAME;

int main(int argc, char **argv) {
    if (argc <= 1) {
        printf("USAGE: data [seed <seed>] [trips <output file> <quantity> <names file> <surnames file> <range initial> <range final> <range precision> <time initial> <time final>] [city <width> <height>]\n");
        return 1;
    }

    int args_read = 1;
    unsigned int seed = time(NULL);

    if (args_read < argc && strcmp(argv[args_read], "seed") == 0) {
        char *seed_str = argv[++args_read];
        seed = strtoul(seed_str, NULL, strlen(seed_str));
        printf("Setting seed to %u.\n", seed);

        args_read++;
    }

    srand(seed);

    if (args_read < argc && strcmp(argv[args_read], "trips") == 0) {
        printf("Generating trips.\n");

        char *output_file_str = argv[++args_read];
        char *quantity_str = argv[++args_read];
        char *names_file_str = argv[++args_read];
        char *surnames_file_str = argv[++args_read];
        char *range_initial_str = argv[++args_read];
        char *range_final_str = argv[++args_read];
        char *range_precision_str = argv[++args_read];
        char *time_initial_str = argv[++args_read];
        char *time_final_str = argv[++args_read];

        printf("Reading names from %s.\n", names_file_str);

        int names_len;
        char **names = read_file_list(names_file_str, &names_len);

        printf("Reading surnames from %s.\n", surnames_file_str);

        int surnames_len;
        char **surnames = read_file_list(surnames_file_str, &surnames_len);

        printf("Setting range from %s to %s with %s precision.\n", range_initial_str, range_final_str, range_precision_str);

        double range_initial = atof(range_initial_str);
        double range_final = atof(range_final_str);
        int range_precision = atoi(range_precision_str);

        printf("Setting time range from %s to %s.\n", time_initial_str, time_final_str);

        long time_initial = atol(time_initial_str);
        long time_final = atol(time_final_str);

        printf("Opening file %s to generate %s trips.\n", output_file_str, quantity_str);

        FILE *output_file = fopen(output_file_str, "w");
        int quantity = atoi(quantity_str);
        fwrite(TRIP_HEADER, sizeof(char), strlen(TRIP_HEADER), output_file);

        for (int i = 0; i < quantity; i++) {
            printf("Generating trip #%d.\n", i + 1);

            trip_t trip;

            trip.id = i;

            char *rand_name = names[(int) ranged_random(0, names_len - 1, 0)];
            char *rand_surname = surnames[(int) ranged_random(0, surnames_len - 1, 0)];
            int name_len = strlen(rand_name);

            strcpy(trip.name, rand_name);
            trip.name[name_len] = ' ';
            strcpy(&trip.name[name_len + 1], rand_surname);

            trip.initial.x = ranged_random(range_initial, range_final, range_precision);
            trip.initial.y = ranged_random(range_initial, range_final, range_precision);

            trip.final.x = ranged_random(range_initial, range_final, range_precision);
            trip.final.y = ranged_random(range_initial, range_final, range_precision);

            long time = ranged_random(time_initial, time_final, 0);
            strftime(trip.timestamp, TRIP_TIME_LEN, "%H:%M:%S %Y-%m-%d", localtime(&time));

            trip.motive = (int) ranged_random(0, MOTIVE_COUNT - 1, 0);

            fprintf(
                output_file,
                "\n%d,%s,%lf,%lf,%lf,%lf,%s,%s",
                trip.id,
                trip.name,
                trip.initial.x,
                trip.initial.y,
                trip.final.x,
                trip.final.y,
                trip.timestamp,
                motive_name[trip.motive]
            );
        }

        fclose(output_file);

        free(names[0]);
        free(names);

        free(surnames[0]);
        free(surnames);

        printf("Saved %d generated trips in %s.\n", quantity, output_file_str);

        args_read++;
    }

    if (args_read < argc && strcmp(argv[args_read], "city") == 0) {
        // TODO: Generate city.

        args_read++;
    }

    return 0;
}