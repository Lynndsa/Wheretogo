$ErrorActionPreference = "Stop"

$pipeName = "WhereToGoTestPipe"

$server = [System.IO.Pipes.NamedPipeServerStream]::new(
    $pipeName,
    [System.IO.Pipes.PipeDirection]::InOut,
    1,
    [System.IO.Pipes.PipeTransmissionMode]::Byte,
    [System.IO.Pipes.PipeOptions]::None
)

try {
    Write-Host "Waiting for client..."
    $server.WaitForConnection()

    Write-Host "Client connected."

    # Header: expected body length = 10 bytes
    $header = [System.BitConverter]::GetBytes([int32]10)

    $server.Write($header, 0, 4)
    $server.Flush()

    Write-Host "Header sent: expected 10 bytes."

    # Send only 3 bytes
    $body = [System.Text.Encoding]::ASCII.GetBytes("ABC")

    $server.Write($body, 0, 3)
    $server.Flush()

    Write-Host "Incomplete body sent: 3 of 10 bytes."
}
catch {
    Write-Host "ERROR: $($_.Exception.Message)"
}
finally {
    $server.Dispose()
    Write-Host "Server closed."
}
