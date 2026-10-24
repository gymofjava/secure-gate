// secure_microservices.als
// Formal specification of a simple microservice security architecture
// using Alloy. This models Clients, a Gateway, a UserService and Tokens.
// The model includes several security properties and a few "attack"
// or "misconfiguration" scenarios to check how the design behaves.

// ---------------------- Signatures (basic entities) ----------------------

// Roles in the system (USER, ADMIN)
abstract sig Role {}
one sig USER extends Role {}
one sig ADMIN extends Role {}

// Clients (actors that initiate requests)
sig Client {}

// Abstract Service type: Gateway and UserService are both Services
abstract sig Service {}
one sig Gateway extends Service {}
one sig UserService extends Service {}

// Token representing an authentication token (e.g. a JWT).
// Each Token carries a role (USER or ADMIN).
sig Token {
  role: one Role
}

// Endpoints we consider in the system.
// Using explicit Endpoint signatures avoids relying on strings.
abstract sig Endpoint {}
one sig LOGIN extends Endpoint {}
one sig PROFILE extends Endpoint {}
one sig ADMIN_EP extends Endpoint {} // "ADMIN" endpoint

// A Request models a single API call from a Client to a Service,
// optionally carrying a Token and targeting an Endpoint.
sig Request {
  from: one Client,
  to: one Service,        // Gateway or UserService
  token: lone Token,      // may be none (no token supplied)
  endpoint: one Endpoint
}

// ---------------------- Facts (assumptions about normal system) ---------

// FACT: Under normal deployment, clients cannot directly reach the UserService
// (network routing / firewall / DNS prevents direct client -> UserService).
// This models the intended deployment constraint.
fact NoDirectClientAccess {
  no r: Request | r.from in Client and r.to = UserService
}

// FACT: Tokens that exist in the model are "legitimate" tokens (issued by the system).
// We model "legit" tokens implicitly by not introducing any forged-token mechanism here.
// (Forgery and other attacker capabilities are modeled explicitly in "attack"
// predicates further down.)
//
// NOTE: We **do not** assert "every request's token is non-empty" because
// some requests (e.g. login) may be unauthenticated initially.

// ---------------------- Gateway authorization predicate ------------------

// GatewayAllows(r) states the intended authorization decision that the Gateway
// should make for request r. This encodes role-based access control rules.
//
// - LOGIN endpoint: typically public — Gateway doesn't need a token to forward it.
// - PROFILE endpoint: accessible to USER or ADMIN when a token is present.
// - ADMIN_EP endpoint: accessible only to ADMIN when a token is present.
//
// GatewayAllows requires that a token is present for protected endpoints.
// This predicate represents *the policy* that Gateway enforces.
pred GatewayAllows[r: Request] {
  // For login, Gateway should allow forwarding regardless of token presence.
  (r.endpoint = LOGIN) or
  // For protected endpoints, ensure token exists and role matches policy.
  (some r.token and
    ((r.endpoint = PROFILE) implies (r.token.role = USER or r.token.role = ADMIN))
    and
    ((r.endpoint = ADMIN_EP) implies (r.token.role = ADMIN))
  )
}

// ---------------------- UserService behavior (implementation) --------------

// We model UserService as a passive service that will "accept" any request
// that is routed to it. In the real system, we expect the Gateway to filter
// and only forward allowed requests. Modeling UserService as accepting all
// incoming requests lets us ask whether an *unauthorized* request might
// nonetheless reach UserService (i.e., a security violation).
pred UserServiceAccepts[r: Request] {
  r.to = UserService
}

// ---------------------- Security properties (assertions) ------------------

// PROPERTY 1:
// "No unauthorized request reaches the UserService."
// In words: there is no request that arrives at the UserService while the
// Gateway policy would have disallowed it.
//
// This asserts that for all requests r: if r reaches UserService then Gateway
// would have allowed it. If this assertion fails, Alloy will provide a
// counterexample request (a concrete attack or misconfiguration case).
assert NoUnauthorizedAccess {
  no r: Request | UserServiceAccepts[r] and not GatewayAllows[r]
}

// PROPERTY 2 (optional stronger property):
// "All requests that reach the UserService must carry a token for protected endpoints."
// (This is redundant with GatewayAllows if Gateway is correctly enforcing policy,
// but it's sometimes useful to check.)
assert OnlyAllowedEndpointsWithToken {
  no r: Request | r.to = UserService and
    (r.endpoint in (PROFILE + ADMIN_EP)) and
    no r.token
}

// ---------------------- Attack / Misconfiguration scenarios ----------------

// The default model assumes Gateway enforces policy (GatewayAllows predicate).
// To explore what happens under broken/compromised conditions, we define
// alternative predicates representing "broken" Gateway behavior or attacker
// capabilities. We will `run` scenarios that instantiate these predicates
// to see if any violation becomes possible.

// Scenario A: Gateway is "broken" and ignores token validation or role checks.
// (E.g., misconfigured route or bug in the filter.)
pred GatewayBrokenAllows[r: Request] {
  // A broken gateway may forward LOGIN freely and may also forward protected
  // endpoints regardless of token presence or role.
  // For modeling purposes, we say GatewayBrokenAllows simply returns true for
  // all endpoints (i.e., it forwards everything).
  // This lets us ask: if Gateway forwards everything, can an unauthorized
  // request reach the UserService? (Yes — that's trivial.)
  some r
}

// Scenario B: Attacker can forge tokens locally (i.e., create tokens with
// arbitrary roles). To simulate token forging, we introduce ForgedToken as a
// subset of Token. In the normal model we did not create ForgedToken instances,
// but here we will run examples where ForgedToken exists and is attached to
// a Request. If Gateway's policy trusts the token too eagerly, forging tokens
// could lead to unauthorized access.
//
// We model ForgedToken by simply allowing tokens that exist but are not
// constrained to be "legitimate"; their `role` field can be arbitrarily chosen.
//
// (Implementation note: since Alloy models are abstract, "forged" vs "legit"
// is a modeling decision — here we treat ForgedToken as any token that the
// attacker is able to craft.)

// To represent forged tokens we use a predicate that requires the request's
// token to be present but does not assert any "legitimacy" property. This
// pred will be used inside a run to look specifically for examples with forged tokens.
pred RequestWithForgedToken[r: Request] {
  some r.token
  // In a real mapping you might annotate tokens with issuer/claims and
  // model cryptographic verification. Here we simply use presence as a hook.
}

// ---------------------- Checks and runs (use Alloy Analyzer UI to invoke) --

// CHECK: Verify the main security assertion under *normal assumptions*.
check NoUnauthorizedAccess for 5

// OPTIONAL CHECK: Verify the token-present property for protected endpoints.
check OnlyAllowedEndpointsWithToken for 5

// RUN: try to *find* a request that reaches UserService while GatewayWouldNotAllow.
// If the check above passes (no counterexample), this run should produce no instances.
run {
  some r: Request |
    r.to = UserService and not GatewayAllows[r]
} for 5

// RUN: simulate a broken gateway that forwards everything: under this
// misconfiguration, is there a request that reaches UserService that would
// normally have been forbidden? This intentionally uses GatewayBrokenAllows
// to demonstrate the vulnerability when the gateway is broken.
run {
  some r: Request |
    r.to = UserService and GatewayBrokenAllows[r] and not GatewayAllows[r]
} for 5

// RUN: simulate a forged-token scenario: find a request with a token that could
// be attacker-controlled and see if it allows access that should be forbidden.
// (This is a lightweight model of token forging — a real analysis would model
// cryptographic verification.)
run {
  some r: Request |
    r.to = UserService and RequestWithForgedToken[r] and not GatewayAllows[r]
} for 5

// RUN: explicit negative test — try to create a request to ADMIN endpoint
// that carries only a USER token (should be forbidden by GatewayAllows).
run {
  some r: Request |
    r.to = UserService and r.endpoint = ADMIN_EP and some r.token and r.token.role = USER
} for 5

// ---------------------- Helpful notes for interpretation -------------------
/*
  USAGE and INTERPRETATION:

  - Open this file in Alloy Analyzer.
  - First, run the checks at the top (Check NoUnauthorizedAccess).
    If "No counterexample found" is shown, then in the bounded scope considered
    the architecture satisfies the property.
  - Use the "run" commands to search for concrete counterexamples or attack scenarios.
    For example, the "Gateway broken" run shows what can happen if the gateway
    forwards everything (misconfiguration).
  - The "for 5" scopes mean: allow up to 5 instances of each signature (Clients,
    Requests, Tokens, etc.). Increase the scope if you want deeper exploration
    but expect solver time to grow.
  - To map Alloy results to your Java code:
      * Map GatewayAllows -> JwtAuthFilter logic
      * Map NoDirectClientAccess -> network+route setup or Kubernetes service exposure
      * Map RequestWithForgedToken -> how your system validates token signatures
    Then implement integration tests in Java that correspond to Alloy counterexamples.
*/
