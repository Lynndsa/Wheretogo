$ErrorActionPreference = "Stop"

$pipeName = "WhereToGoTestPipe"

function Read-ExactBytes {
    param(
        [System.IO.Stream]$Stream,
        [int]$Count,
        [switch]$AllowEof
    )

    $buffer = New-Object byte[] $Count
    $offset = 0

    while ($offset -lt $Count) {
        $read = $Stream.Read($buffer, $offset, $Count - $offset)

        if ($read -le 0) {
            if ($offset -eq 0 -and $AllowEof) {
                return $null
            }

            throw "Truncated frame: expected $Count bytes, received $offset."
        }

        $offset += $read
        Write-Host "Read chunk: $read bytes"
    }

    return ,$buffer
}

$client = [System.IO.Pipes.NamedPipeClientStream]::new(
    ".",
    $pipeName,
    [System.IO.Pipes.PipeDirection]::InOut
)

try {
    Write-Host "Connecting to server..."
    $client.Connect(10000)

    Write-Host "Connected."

    $header = Read-ExactBytes -Stream $client -Count 4

    $bodyLength = [System.BitConverter]::ToInt32($header, 0)

    Write-Host "Expected body length: $bodyLength bytes"

    if ($bodyLength -lt 0 -or $bodyLength -gt 1024) {
        throw "Invalid message length: $bodyLength"
    }

    $body = Read-ExactBytes -Stream $client -Count $bodyLength

    $message = [System.Text.Encoding]::UTF8.GetString($body)

    Write-Host "Received message: $message"
}
catch {
    Write-Host "ERROR: $($_.Exception.Message)"
}
finally {
    $client.Dispose()
    Write-Host "Client closed."
}
