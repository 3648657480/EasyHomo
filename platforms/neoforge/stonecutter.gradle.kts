stonecutter active "26.3-neoforge"

stonecutter parameters {
    val (version, loader) = current.project.split('-', limit = 2)
    properties {
        tags(version, loader)
    }
    constants {
        match(loader, "neoforge")
    }
}
