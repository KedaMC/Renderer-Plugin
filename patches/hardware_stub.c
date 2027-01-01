/* libhardware is not visible to apps. Failing here makes Mesa's gralloc
 * backends fall back cleanly. */
struct hw_module_t;

int hw_get_module(const char *id, const struct hw_module_t **module)
{
    (void) id;
    if (module)
        *module = 0;
    return -1;
}
