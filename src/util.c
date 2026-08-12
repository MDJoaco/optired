#include "util.h"

#include "stdlib.h"
#include "stdio.h"
#include "math.h"
#include "string.h"

double ranged_random(int min, int max, int dec) {
    if (dec < 0)
        return ranged_random(min, max, -dec);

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