package io.github.kotlinmania.anyhow

import io.github.kotlinmania.rustlang.core.result.Result as RustResult

/**
 * Equivalent to `Ok<_, anyhow.Error>(value)`.
 *
 * This simplifies creation of an `anyhow.Result` in places where type
 * inference cannot deduce the `E` type of the result &mdash; without needing
 * to write `Ok<_, anyhow.Error>(value)`.
 *
 * One might think that `anyhow.Result.Ok(value)` would work in such cases
 * but it does not.
 *
 * ```console
 * error[E0282]: type annotations needed for `std.result.Result<i32, E>`
 *   --> src/main.rs:11:13
 *    |
 * 11 |     let _ = anyhow.Result.Ok(1);
 *    |         -   ^^^^^^^^^^^^^^^^^^ cannot infer type for type parameter `E` declared on the enum `Result`
 *    |         |
 *    |         consider giving this pattern the explicit type `std.result.Result<i32, E>`, where the type parameter `E` is specified
 * ```
 */
public fun <T> ok(value: T): Result<T, Error> = RustResult.Ok<T, Error>(value)
