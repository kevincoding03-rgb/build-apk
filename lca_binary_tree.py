def find_lca(x, y):
    while x != y:
        if x > y:
            x = x // 2
        else:
            y = y // 2
    return x

x, y = map(int, input().split())
print(find_lca(x, y))